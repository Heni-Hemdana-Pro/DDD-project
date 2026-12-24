package com.eventstorming.board.adapter.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

@Component
public class OutboxDispatcher {

    private static final Logger logger = LoggerFactory.getLogger(OutboxDispatcher.class);

    private final OutboxDeliveryService delivery;
    private final KafkaMessageSender kafka;

    public OutboxDispatcher(OutboxDeliveryService delivery, KafkaMessageSender kafka) {
        this.delivery = delivery;
        this.kafka = kafka;
    }

    @Scheduled(fixedDelayString = "${board.outbox.poll-interval-ms:1000}")
    public void dispatch() {
        for (OutboxDeliveryService.PendingMessage message : delivery.claimDueMessages()) {
            try {
                kafka.send(message.topic(), message.key(), message.envelope());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                recordFailure(message, e);
                return;
            } catch (ExecutionException | TimeoutException | RuntimeException e) {
                recordFailure(message, e);
                continue;
            }
            try {
                if (!delivery.markPublished(message)) {
                    logger.warn("Outbox message {} was acknowledged but its lease was no longer owned", message.id());
                }
            } catch (RuntimeException e) {
                logger.error("Kafka acknowledged outbox message {}, but its published status could not be recorded",
                        message.id(), e);
            }
        }
    }

    private void recordFailure(OutboxDeliveryService.PendingMessage message, Exception failure) {
        if (delivery.scheduleRetry(message, failure)) {
            logger.warn("Kafka delivery failed for outbox message {}; it will be retried", message.id(), failure);
        } else {
            logger.error("Could not schedule retry for outbox message {}; its lease may have expired",
                    message.id(), failure);
        }
    }
}
