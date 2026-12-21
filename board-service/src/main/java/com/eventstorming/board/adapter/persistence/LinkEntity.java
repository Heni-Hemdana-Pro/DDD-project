package com.eventstorming.board.adapter.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "links")
public class LinkEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String fromNoteId;
    private String toNoteId;

    public LinkEntity() {}

    public LinkEntity(String fromNoteId, String toNoteId) {
        this.fromNoteId = fromNoteId;
        this.toNoteId = toNoteId;
    }

    public String getFromNoteId() { return fromNoteId; }
    public String getToNoteId() { return toNoteId; }
}
