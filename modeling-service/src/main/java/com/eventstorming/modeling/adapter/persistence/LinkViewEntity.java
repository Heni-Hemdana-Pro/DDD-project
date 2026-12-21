package com.eventstorming.modeling.adapter.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "link_views")
public class LinkViewEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String boardId;
    private String fromNoteId;
    private String toNoteId;

    public LinkViewEntity() {}

    public LinkViewEntity(String boardId, String fromNoteId, String toNoteId) {
        this.boardId = boardId;
        this.fromNoteId = fromNoteId;
        this.toNoteId = toNoteId;
    }

    public String getBoardId() { return boardId; }
    public String getFromNoteId() { return fromNoteId; }
    public String getToNoteId() { return toNoteId; }
}
