package com.eventstorming.export.adapter.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "exports")
public class ExportEntity {

    @Id
    private String boardId;

    @Column(columnDefinition = "TEXT")
    private String mermaid;

    public ExportEntity() {}

    public ExportEntity(String boardId, String mermaid) {
        this.boardId = boardId;
        this.mermaid = mermaid;
    }

    public String getBoardId() { return boardId; }
    public String getMermaid() { return mermaid; }
}
