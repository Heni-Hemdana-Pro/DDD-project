package com.eventstorming.board.adapter.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "outbox_messages", indexes = {
        @Index(name = "idx_outbox_delivery", columnList = "status,next_attempt_at,created_at"),
        @Index(name = "idx_outbox_aggregate_order", columnList = "aggregate_id,created_at")
})
public class OutboxEntity {

    public enum Status { PENDING, PROCESSING, PUBLISHED }

    @Id
    private String id;
    @Column(nullable = false)
    private String topic;
    @Column(name = "message_key")
    private String messageKey;
    @Column(name = "aggregate_id", nullable = false)
    private String aggregateId;
    @Lob
    @Column(nullable = false)
    private String envelope;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;
    @Column(nullable = false)
    private int attempts;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;
    @Column(name = "locked_until")
    private Instant lockedUntil;
    @Column(name = "lease_token")
    private String leaseToken;
    @Column(name = "published_at")
    private Instant publishedAt;
    @Column(name = "last_error", length = 2000)
    private String lastError;

    protected OutboxEntity() {}

    public OutboxEntity(String id, String topic, String messageKey, String aggregateId, String envelope, Instant now) {
        this.id = id;
        this.topic = topic;
        this.messageKey = messageKey;
        this.aggregateId = aggregateId;
        this.envelope = envelope;
        this.status = Status.PENDING;
        this.createdAt = now;
        this.nextAttemptAt = now;
    }

    public String getId() { return id; }
    public String getTopic() { return topic; }
    public String getMessageKey() { return messageKey; }
    public String getAggregateId() { return aggregateId; }
    public String getEnvelope() { return envelope; }
    public Status getStatus() { return status; }
    public int getAttempts() { return attempts; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getNextAttemptAt() { return nextAttemptAt; }
    public Instant getLockedUntil() { return lockedUntil; }
    public String getLeaseToken() { return leaseToken; }
    public Instant getPublishedAt() { return publishedAt; }
    public String getLastError() { return lastError; }
}
