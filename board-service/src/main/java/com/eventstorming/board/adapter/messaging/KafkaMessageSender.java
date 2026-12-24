package com.eventstorming.board.adapter.messaging;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

public interface KafkaMessageSender {
    void send(String topic, String key, String envelope)
            throws InterruptedException, ExecutionException, TimeoutException;
}
