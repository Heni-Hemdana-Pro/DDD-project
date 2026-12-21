package com.eventstorming.board.application;

// Machine à états pure du saga FinalizeBoard (aucune dépendance technique)
public class FinalizeBoardProcess {

    public enum State { VALIDATING, EXPORTING, COMPLETED, FAILED }

    private final String id;
    private final String boardId;
    private State state;
    private String reason;

    private FinalizeBoardProcess(String id, String boardId, State state, String reason) {
        this.id = id;
        this.boardId = boardId;
        this.state = state;
        this.reason = reason;
    }

    public static FinalizeBoardProcess start(String id, String boardId) {
        return new FinalizeBoardProcess(id, boardId, State.VALIDATING, null);
    }

    public static FinalizeBoardProcess rehydrate(String id, String boardId, State state, String reason) {
        return new FinalizeBoardProcess(id, boardId, state, reason);
    }

    public void onModelValidated() {
        requireState(State.VALIDATING);
        this.state = State.EXPORTING;
    }

    public void onExportGenerated() {
        requireState(State.EXPORTING);
        this.state = State.COMPLETED;
    }

    public void onFailed(String reason) {
        if (state == State.COMPLETED || state == State.FAILED) {
            throw new IllegalStateException("Saga already finished: " + state);
        }
        this.state = State.FAILED;
        this.reason = reason;
    }

    private void requireState(State expected) {
        if (state != expected) {
            throw new IllegalStateException("Expected saga state " + expected + " but was " + state);
        }
    }

    public String id() { return id; }
    public String boardId() { return boardId; }
    public State state() { return state; }
    public String reason() { return reason; }
}
