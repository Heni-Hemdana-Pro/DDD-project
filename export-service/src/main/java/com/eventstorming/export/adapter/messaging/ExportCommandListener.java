package com.eventstorming.export.adapter.messaging;

import com.eventstorming.contracts.MessageEnvelope;
import com.eventstorming.contracts.SagaMessages.ExportFailed;
import com.eventstorming.contracts.SagaMessages.ExportGenerated;
import com.eventstorming.contracts.SagaMessages.GenerateExport;
import com.eventstorming.export.adapter.persistence.ExportEntity;
import com.eventstorming.export.adapter.persistence.SpringDataExportRepository;
import com.eventstorming.export.application.GenerateExportHandler;
import com.eventstorming.export.application.GenerateExportHandler.ExportResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

// Consomme GenerateExport, génère le Mermaid depuis le snapshot et répond directement via KafkaTemplate
@Component
public class ExportCommandListener {

    private final GenerateExportHandler handler;
    private final SpringDataExportRepository exports;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public ExportCommandListener(GenerateExportHandler handler,
                                 SpringDataExportRepository exports,
                                 KafkaTemplate<String, String> kafka,
                                 ObjectMapper mapper) {
        this.handler = handler;
        this.exports = exports;
        this.kafka = kafka;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "saga.export.cmd", groupId = "export-service")
    public void onGenerateExport(String rawMessage) throws Exception {
        MessageEnvelope env = mapper.readValue(rawMessage, MessageEnvelope.class);
        GenerateExport cmd = mapper.readValue(env.payload(), GenerateExport.class);
        String boardId = cmd.snapshot().boardId();

        ExportResult result = handler.handle(cmd.snapshot());
        switch (result) {
            case ExportResult.Success ok -> {
                exports.save(new ExportEntity(boardId, ok.diagram().mermaid()));
                sendReply(cmd.sagaId(), "ExportGenerated", boardId, new ExportGenerated(cmd.sagaId(), boardId));
            }
            case ExportResult.Failure err ->
                sendReply(cmd.sagaId(), "ExportFailed", boardId, new ExportFailed(cmd.sagaId(), boardId, err.reason()));
        }
    }

    private void sendReply(String sagaId, String type, String boardId, Object payload) throws Exception {
        String json = mapper.writeValueAsString(payload);
        MessageEnvelope reply = new MessageEnvelope(UUID.randomUUID().toString(), type, boardId, json);
        kafka.send("saga.export.reply", sagaId, mapper.writeValueAsString(reply));
    }
}
