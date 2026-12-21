package com.eventstorming.board.adapter.messaging;

import com.eventstorming.board.application.FinalizeBoardHandler;
import com.eventstorming.contracts.MessageEnvelope;
import com.eventstorming.contracts.SagaMessages.ExportFailed;
import com.eventstorming.contracts.SagaMessages.ExportGenerated;
import com.eventstorming.contracts.SagaMessages.ModelRejected;
import com.eventstorming.contracts.SagaMessages.ModelValidated;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SagaReplyListener {

    private final FinalizeBoardHandler finalizeBoard;
    private final ObjectMapper mapper;

    public SagaReplyListener(FinalizeBoardHandler finalizeBoard, ObjectMapper mapper) {
        this.finalizeBoard = finalizeBoard;
        this.mapper = mapper;
    }

    @KafkaListener(topics = {"saga.validate.reply", "saga.export.reply"}, groupId = "board-service")
    @Transactional
    public void onReply(String rawMessage) throws Exception {
        MessageEnvelope env = mapper.readValue(rawMessage, MessageEnvelope.class);
        switch (env.type()) {
            case "ModelValidated" -> {
                ModelValidated reply = mapper.readValue(env.payload(), ModelValidated.class);
                finalizeBoard.onModelValidated(reply.sagaId());
            }
            case "ModelRejected" -> {
                ModelRejected reply = mapper.readValue(env.payload(), ModelRejected.class);
                finalizeBoard.onFailed(reply.sagaId(), String.join("; ", reply.findings()));
            }
            case "ExportGenerated" -> {
                ExportGenerated reply = mapper.readValue(env.payload(), ExportGenerated.class);
                finalizeBoard.onExportGenerated(reply.sagaId());
            }
            case "ExportFailed" -> {
                ExportFailed reply = mapper.readValue(env.payload(), ExportFailed.class);
                finalizeBoard.onFailed(reply.sagaId(), reply.reason());
            }
            default -> { }
        }
    }
}
