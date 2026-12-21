package com.eventstorming.board.domain;

public sealed interface BoardEvent {

    String boardId();

    record BoardCreated(String boardId, String name) implements BoardEvent {}

    record NoteAdded(String boardId, String noteId, String kind, String text) implements BoardEvent {}

    record NotesLinked(String boardId, String fromNoteId, String toNoteId) implements BoardEvent {}

    record BoardLocked(String boardId) implements BoardEvent {}

    record BoardUnlocked(String boardId) implements BoardEvent {}

    record BoardFinalized(String boardId) implements BoardEvent {}
}
