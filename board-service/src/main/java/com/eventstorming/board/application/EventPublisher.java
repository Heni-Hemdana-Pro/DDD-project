package com.eventstorming.board.application;

public interface EventPublisher {
    void publish(String topic, String key, String type, String aggregateId, Object payload);
}
