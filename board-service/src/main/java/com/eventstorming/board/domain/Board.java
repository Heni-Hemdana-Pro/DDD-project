package com.eventstorming.board.domain;

import java.util.ArrayList;
import java.util.List;

// Racine d'agrégat pure Java : garantit tous les invariants métier du board
public class Board {

    public enum Status { OPEN, LOCKED, FINALIZED }
    public enum NoteKind { EVENT, COMMAND, ACTOR }
    public record Note(String id, NoteKind kind, String text) {}
    public record Link(String fromNoteId, String toNoteId) {}

    private final String id;
    private final String name;
    private Status status;
    private final List<Note> notes;
    private final List<Link> links;
    private final List<BoardEvent> domainEvents = new ArrayList<>();

    private Board(String id, String name, Status status, List<Note> notes, List<Link> links) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.notes = new ArrayList<>(notes);
        this.links = new ArrayList<>(links);
    }

    public static Board create(String id, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Board name must not be blank");
        }
        Board board = new Board(id, name.trim(), Status.OPEN, List.of(), List.of());
        board.domainEvents.add(new BoardEvent.BoardCreated(id, board.name));
        return board;
    }

    // Reconstruit l'agrégat depuis la base sans réémettre d'événements
    public static Board rehydrate(String id, String name, Status status, List<Note> notes, List<Link> links) {
        return new Board(id, name, status, notes, links);
    }

    public void addNote(String noteId, NoteKind kind, String text) {
        requireStatus(Status.OPEN);
        if (text == null || text.isBlank() || text.length() > 140) {
            throw new IllegalArgumentException("Note text must be between 1 and 140 characters");
        }
        Note note = new Note(noteId, kind, text.trim());
        notes.add(note);
        domainEvents.add(new BoardEvent.NoteAdded(id, noteId, kind.name(), note.text()));
    }

    public void linkNotes(String fromNoteId, String toNoteId) {
        requireStatus(Status.OPEN);
        if (fromNoteId.equals(toNoteId)) {
            throw new IllegalArgumentException("Cannot link a note to itself");
        }
        Note from = requireNote(fromNoteId);
        Note to = requireNote(toNoteId);
        if (!isAllowedPair(from.kind(), to.kind())) {
            throw new IllegalArgumentException("Allowed links: ACTOR->COMMAND or COMMAND->EVENT");
        }
        links.add(new Link(fromNoteId, toNoteId));
        domainEvents.add(new BoardEvent.NotesLinked(id, fromNoteId, toNoteId));
    }

    public void lock() {
        requireStatus(Status.OPEN);
        status = Status.LOCKED;
        domainEvents.add(new BoardEvent.BoardLocked(id));
    }

    public void unlock() {
        requireStatus(Status.LOCKED);
        status = Status.OPEN;
        domainEvents.add(new BoardEvent.BoardUnlocked(id));
    }

    public void finalizeBoard() {
        requireStatus(Status.LOCKED);
        status = Status.FINALIZED;
        domainEvents.add(new BoardEvent.BoardFinalized(id));
    }

    public List<BoardEvent> pullDomainEvents() {
        List<BoardEvent> events = List.copyOf(domainEvents);
        domainEvents.clear();
        return events;
    }

    private Note requireNote(String noteId) {
        return notes.stream()
                .filter(n -> n.id().equals(noteId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Note not found: " + noteId));
    }

    private boolean isAllowedPair(NoteKind from, NoteKind to) {
        return (from == NoteKind.ACTOR && to == NoteKind.COMMAND)
                || (from == NoteKind.COMMAND && to == NoteKind.EVENT);
    }

    private void requireStatus(Status expected) {
        if (status != expected) {
            throw new IllegalStateException("Expected status " + expected + " but was " + status);
        }
    }

    public String id() { return id; }
    public String name() { return name; }
    public Status status() { return status; }
    public List<Note> notes() { return List.copyOf(notes); }
    public List<Link> links() { return List.copyOf(links); }
}
