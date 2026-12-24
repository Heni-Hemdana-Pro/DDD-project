package com.eventstorming.modeling.adapter.messaging;

import com.eventstorming.contracts.MessageEnvelope;
import com.eventstorming.modeling.adapter.persistence.InboxMessageEntity;
import com.eventstorming.modeling.adapter.persistence.LinkViewEntity;
import com.eventstorming.modeling.adapter.persistence.NoteViewEntity;
import com.eventstorming.modeling.adapter.persistence.SpringDataInboxRepository;
import com.eventstorming.modeling.adapter.persistence.SpringDataLinkViewRepository;
import com.eventstorming.modeling.adapter.persistence.SpringDataNoteViewRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Met à jour la vue de lecture (CQRS) à partir des événements publiés par Board
@Component
public class BoardEventsListener {

    private final SpringDataNoteViewRepository notes;
    private final SpringDataLinkViewRepository links;
    private final SpringDataInboxRepository inbox;
    private final ObjectMapper mapper;

    public BoardEventsListener(SpringDataNoteViewRepository notes,
                               SpringDataLinkViewRepository links,
                               SpringDataInboxRepository inbox,
                               ObjectMapper mapper) {
        this.notes = notes;
        this.links = links;
        this.inbox = inbox;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "board.events", groupId = "modeling-service")
    @Transactional
    public void onBoardEvent(String rawMessage) throws Exception {
        MessageEnvelope env = mapper.readValue(rawMessage, MessageEnvelope.class);
        if (inbox.existsById(env.messageId())) {
            return;
        }
        inbox.save(new InboxMessageEntity(env.messageId()));
        JsonNode payload = mapper.readTree(env.payload());
        switch (env.type()) {
            case "NoteAdded" -> notes.save(new NoteViewEntity(
                    payload.get("noteId").asText(),
                    payload.get("boardId").asText(),
                    payload.get("kind").asText(),
                    payload.get("text").asText()));
            case "NotesLinked" -> links.save(new LinkViewEntity(
                    payload.get("boardId").asText(),
                    payload.get("fromNoteId").asText(),
                    payload.get("toNoteId").asText()));
            default -> { }
        }
    }
}
