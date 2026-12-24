package com.eventstorming.board.adapter.messaging;

import com.eventstorming.board.adapter.persistence.OutboxEntity;
import com.eventstorming.board.adapter.persistence.SpringDataOutboxRepository;
import com.eventstorming.board.application.EventPublisher;
import com.eventstorming.contracts.MessageEnvelope;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class OutboxEventPublisher implements EventPublisher {

    private final SpringDataOutboxRepository outbox;
    private final ObjectMapper mapper;

    public OutboxEventPublisher(SpringDataOutboxRepository outbox, ObjectMapper mapper) {
        this.outbox = outbox;
        this.mapper = mapper;
    }

    @Override
    public void publish(String topic, String key, String type, String aggregateId, Object payload) {
        try {
            String messageId = UUID.randomUUID().toString();
            MessageEnvelope envelope = new MessageEnvelope(
                    messageId, type, aggregateId, mapper.writeValueAsString(payload));
            outbox.save(new OutboxEntity(
                    messageId, topic, key, aggregateId, mapper.writeValueAsString(envelope), Instant.now()));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize outbox message", e);
        }
    }
}
