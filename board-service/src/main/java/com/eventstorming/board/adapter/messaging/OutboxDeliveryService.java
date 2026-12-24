package com.eventstorming.board.adapter.messaging;

import com.eventstorming.board.adapter.persistence.OutboxEntity;
import com.eventstorming.board.adapter.persistence.SpringDataOutboxRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OutboxDeliveryService {

    public record PendingMessage(String id, String topic, String key, String envelope, String leaseToken, int attempts) {}

    private static final Duration MAX_BACKOFF = Duration.ofMinutes(5);

    private final SpringDataOutboxRepository outbox;
    private final int batchSize;
    private final Duration leaseDuration;

    public OutboxDeliveryService(SpringDataOutboxRepository outbox,
                                 @Value("${board.outbox.batch-size:20}") int batchSize,
                                 @Value("${board.outbox.lease-ms:300000}") long leaseMs) {
        if (batchSize < 1 || leaseMs < 1) {
            throw new IllegalArgumentException("Outbox batch size and lease duration must be positive");
        }
        this.outbox = outbox;
        this.batchSize = batchSize;
        this.leaseDuration = Duration.ofMillis(leaseMs);
    }

    @Transactional
    public List<PendingMessage> claimDueMessages() {
        Instant now = Instant.now();
        List<OutboxEntity> candidates = outbox.findNextMessages(
                now, OutboxEntity.Status.PENDING, OutboxEntity.Status.PROCESSING,
                PageRequest.of(0, batchSize));
        List<PendingMessage> claimed = new ArrayList<>(candidates.size());
        for (OutboxEntity candidate : candidates) {
            String leaseToken = UUID.randomUUID().toString();
            int updated = outbox.claim(
                    candidate.getId(), now, now.plus(leaseDuration), leaseToken,
                    OutboxEntity.Status.PENDING, OutboxEntity.Status.PROCESSING);
            if (updated == 1) {
                claimed.add(new PendingMessage(
                        candidate.getId(), candidate.getTopic(), candidate.getMessageKey(),
                        candidate.getEnvelope(), leaseToken, candidate.getAttempts()));
            }
        }
        return claimed;
    }

    @Transactional
    public boolean markPublished(PendingMessage message) {
        return outbox.markPublished(
                message.id(), message.leaseToken(), OutboxEntity.Status.PUBLISHED,
                OutboxEntity.Status.PROCESSING, Instant.now()) == 1;
    }

    @Transactional
    public boolean scheduleRetry(PendingMessage message, Exception failure) {
        int nextAttempt = message.attempts() + 1;
        long maxBackoffSeconds = Math.min(1L << Math.min(nextAttempt - 1, 30), MAX_BACKOFF.toSeconds());
        long backoffSeconds = ThreadLocalRandom.current().nextLong(
                Math.max(1, maxBackoffSeconds / 2), maxBackoffSeconds + 1);
        Instant nextAttemptAt = Instant.now().plusSeconds(backoffSeconds);
        String error = failure.getMessage() == null ? failure.getClass().getName() : failure.getMessage();
        if (error.length() > 2000) {
            error = error.substring(0, 2000);
        }
        return outbox.scheduleRetry(
                message.id(), message.leaseToken(), OutboxEntity.Status.PENDING,
                OutboxEntity.Status.PROCESSING, nextAttemptAt, error) == 1;
    }
}
