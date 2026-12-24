package com.eventstorming.board.adapter.messaging;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class KafkaTemplateMessageSender implements KafkaMessageSender {

    private final KafkaTemplate<String, String> kafka;
    private final Duration sendTimeout;

    public KafkaTemplateMessageSender(KafkaTemplate<String, String> kafka,
                                      @Value("${board.outbox.send-timeout-ms:10000}") long sendTimeoutMs) {
        if (sendTimeoutMs < 1) {
            throw new IllegalArgumentException("Outbox send timeout must be positive");
        }
        this.kafka = kafka;
        this.sendTimeout = Duration.ofMillis(sendTimeoutMs);
    }

    @Override
    public void send(String topic, String key, String envelope)
            throws InterruptedException, ExecutionException, TimeoutException {
        kafka.send(topic, key, envelope).get(sendTimeout.toMillis(), TimeUnit.MILLISECONDS);
    }
}
