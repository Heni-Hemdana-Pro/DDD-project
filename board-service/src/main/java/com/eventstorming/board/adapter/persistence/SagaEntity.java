package com.eventstorming.board.adapter.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sagas")
public class SagaEntity {

    @Id
    private String id;
    private String boardId;
    private String state;
    private String reason;

    public SagaEntity() {}

    public SagaEntity(String id, String boardId, String state, String reason) {
        this.id = id;
        this.boardId = boardId;
        this.state = state;
        this.reason = reason;
    }

    public String getId() { return id; }
    public String getBoardId() { return boardId; }
    public String getState() { return state; }
    public String getReason() { return reason; }
}
