package com.eventstorming.modeling.adapter.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "note_views")
public class NoteViewEntity {

    @Id
    private String id;
    private String boardId;
    private String kind;
    private String text;

    public NoteViewEntity() {}

    public NoteViewEntity(String id, String boardId, String kind, String text) {
        this.id = id;
        this.boardId = boardId;
        this.kind = kind;
        this.text = text;
    }

    public String getId() { return id; }
    public String getBoardId() { return boardId; }
    public String getKind() { return kind; }
    public String getText() { return text; }
}
