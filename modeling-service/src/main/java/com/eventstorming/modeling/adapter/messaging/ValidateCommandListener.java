package com.eventstorming.modeling.adapter.messaging;

import com.eventstorming.contracts.MessageEnvelope;
import com.eventstorming.contracts.SagaMessages.ModelRejected;
import com.eventstorming.contracts.SagaMessages.ModelValidated;
import com.eventstorming.contracts.SagaMessages.ValidateModel;
import com.eventstorming.modeling.adapter.persistence.SpringDataLinkViewRepository;
import com.eventstorming.modeling.adapter.persistence.SpringDataNoteViewRepository;
import com.eventstorming.modeling.domain.ModelLinter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

// Consomme ValidateModel et répond directement via KafkaTemplate
@Component
public class ValidateCommandListener {

    private final SpringDataNoteViewRepository noteRepo;
    private final SpringDataLinkViewRepository linkRepo;
    private final ModelLinter linter;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public ValidateCommandListener(SpringDataNoteViewRepository noteRepo,
                                   SpringDataLinkViewRepository linkRepo,
                                   ModelLinter linter,
                                   KafkaTemplate<String, String> kafka,
                                   ObjectMapper mapper) {
        this.noteRepo = noteRepo;
        this.linkRepo = linkRepo;
        this.linter = linter;
        this.kafka = kafka;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "saga.validate.cmd", groupId = "modeling-service")
    public void onValidate(String rawMessage) throws Exception {
        MessageEnvelope env = mapper.readValue(rawMessage, MessageEnvelope.class);
        ValidateModel cmd = mapper.readValue(env.payload(), ValidateModel.class);

        List<ModelLinter.Note> notes = noteRepo.findByBoardId(cmd.boardId()).stream()
                .map(n -> new ModelLinter.Note(n.getId(), n.getKind(), n.getText())).toList();
        List<ModelLinter.Link> links = linkRepo.findByBoardId(cmd.boardId()).stream()
                .map(l -> new ModelLinter.Link(l.getFromNoteId(), l.getToNoteId())).toList();

        List<String> findings = linter.lint(notes, links);
        if (findings.isEmpty()) {
            sendReply(cmd.sagaId(), "ModelValidated", cmd.boardId(), new ModelValidated(cmd.sagaId(), cmd.boardId()));
        } else {
            sendReply(cmd.sagaId(), "ModelRejected", cmd.boardId(), new ModelRejected(cmd.sagaId(), cmd.boardId(), findings));
        }
    }

    private void sendReply(String sagaId, String type, String boardId, Object payload) throws Exception {
        String json = mapper.writeValueAsString(payload);
        MessageEnvelope reply = new MessageEnvelope(UUID.randomUUID().toString(), type, boardId, json);
        kafka.send("saga.validate.reply", sagaId, mapper.writeValueAsString(reply));
    }
}
