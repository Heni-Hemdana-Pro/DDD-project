package com.eventstorming.board.adapter.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "notes")
public class NoteEntity {

    @Id
    private String id;
    private String kind;
    private String text;

    public NoteEntity() {}

    public NoteEntity(String id, String kind, String text) {
        this.id = id;
        this.kind = kind;
        this.text = text;
    }

    public String getId() { return id; }
    public String getKind() { return kind; }
    public String getText() { return text; }
}
