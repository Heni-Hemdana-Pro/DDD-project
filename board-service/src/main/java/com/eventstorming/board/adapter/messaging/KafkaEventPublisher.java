package com.eventstorming.board.adapter.messaging;

import com.eventstorming.board.application.EventPublisher;
import com.eventstorming.contracts.MessageEnvelope;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class KafkaEventPublisher implements EventPublisher {

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public KafkaEventPublisher(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka;
        this.mapper = mapper;
    }

    @Override
    public void publish(String topic, String key, String type, String aggregateId, Object payload) {
        try {
            String jsonPayload = mapper.writeValueAsString(payload);
            MessageEnvelope env = new MessageEnvelope(
                    UUID.randomUUID().toString(), type, aggregateId, jsonPayload);
            kafka.send(topic, key, mapper.writeValueAsString(env));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to publish Kafka message", e);
        }
    }
}
