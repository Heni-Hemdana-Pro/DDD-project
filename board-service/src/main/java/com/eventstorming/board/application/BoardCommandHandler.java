package com.eventstorming.board.application;

import com.eventstorming.board.domain.Board;
import com.eventstorming.board.domain.BoardEvent;
import com.eventstorming.board.domain.BoardRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

// Regroupe les commandes d'écriture simples sur l'agrégat Board
public class BoardCommandHandler {

    private final BoardRepository boards;
    private final EventPublisher publisher;

    public BoardCommandHandler(BoardRepository boards, EventPublisher publisher) {
        this.boards = boards;
        this.publisher = publisher;
    }

    @Transactional
    public Board createBoard(String name) {
        Board board = Board.create(UUID.randomUUID().toString(), name);
        saveAndPublish(board);
        return board;
    }

    @Transactional
    public String addNote(String boardId, Board.NoteKind kind, String text) {
        Board board = requireBoard(boardId);
        String noteId = UUID.randomUUID().toString();
        board.addNote(noteId, kind, text);
        saveAndPublish(board);
        return noteId;
    }

    @Transactional
    public void linkNotes(String boardId, String fromNoteId, String toNoteId) {
        Board board = requireBoard(boardId);
        board.linkNotes(fromNoteId, toNoteId);
        saveAndPublish(board);
    }

    private Board requireBoard(String boardId) {
        return boards.findById(boardId)
                .orElseThrow(() -> new IllegalArgumentException("Board not found: " + boardId));
    }

    private void saveAndPublish(Board board) {
        boards.save(board);
        for (BoardEvent event : board.pullDomainEvents()) {
            publisher.publish("board.events", board.id(), event.getClass().getSimpleName(), board.id(), event);
        }
    }
}
