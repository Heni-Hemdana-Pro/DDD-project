package com.eventstorming.board.adapter.rest;

import com.eventstorming.board.application.BoardCommandHandler;
import com.eventstorming.board.application.FinalizeBoardHandler;
import com.eventstorming.board.application.FinalizeBoardProcess;
import com.eventstorming.board.application.SagaRepository;
import com.eventstorming.board.domain.Board;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class BoardController {

    private final BoardCommandHandler commands;
    private final FinalizeBoardHandler finalizeBoard;
    private final SagaRepository sagas;

    public BoardController(BoardCommandHandler commands,
                           FinalizeBoardHandler finalizeBoard,
                           SagaRepository sagas) {
        this.commands = commands;
        this.finalizeBoard = finalizeBoard;
        this.sagas = sagas;
    }

    record CreateBoardRequest(String name) {}
    record AddNoteRequest(Board.NoteKind kind, String text) {}
    record LinkNotesRequest(String fromNoteId, String toNoteId) {}

    @PostMapping("/boards")
    @Transactional
    public ResponseEntity<Map<String, String>> create(@RequestBody CreateBoardRequest req) {
        Board board = commands.createBoard(req.name());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("id", board.id(), "name", board.name(), "status", board.status().name()));
    }

    @PostMapping("/boards/{id}/notes")
    @Transactional
    public ResponseEntity<Map<String, String>> addNote(@PathVariable String id, @RequestBody AddNoteRequest req) {
        String noteId = commands.addNote(id, req.kind(), req.text());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("id", noteId, "kind", req.kind().name(), "text", req.text()));
    }

    @PostMapping("/boards/{id}/links")
    @Transactional
    public ResponseEntity<Map<String, String>> linkNotes(@PathVariable String id, @RequestBody LinkNotesRequest req) {
        commands.linkNotes(id, req.fromNoteId(), req.toNoteId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("fromNoteId", req.fromNoteId(), "toNoteId", req.toNoteId()));
    }

    @PostMapping("/boards/{id}/finalize")
    @Transactional
    public ResponseEntity<Map<String, String>> finalizeBoard(@PathVariable String id) {
        String sagaId = finalizeBoard.start(id);
        return ResponseEntity.accepted().body(Map.of("sagaId", sagaId));
    }

    @GetMapping("/sagas/{id}")
    public ResponseEntity<Map<String, Object>> getSaga(@PathVariable String id) {
        return sagas.findById(id)
                .map(this::toSagaResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    private Map<String, Object> toSagaResponse(FinalizeBoardProcess saga) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", saga.id());
        body.put("boardId", saga.boardId());
        body.put("state", saga.state().name());
        body.put("reason", saga.reason());
        return body;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> conflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
    }
}
