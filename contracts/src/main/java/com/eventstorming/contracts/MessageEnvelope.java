package com.eventstorming.contracts;

// Enveloppe commune à tous les messages Kafka (payload = JSON sérialisé)
public record MessageEnvelope(
        String messageId,
        String type,
        String aggregateId,
        String payload
) {
}
