package com.eventstorming.board.application;

import com.eventstorming.board.domain.Board;
import com.eventstorming.board.domain.BoardEvent;
import com.eventstorming.board.domain.BoardRepository;
import com.eventstorming.contracts.BoardSnapshot;
import com.eventstorming.contracts.SagaMessages.GenerateExport;
import com.eventstorming.contracts.SagaMessages.ValidateModel;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class FinalizeBoardHandler {

    private final BoardRepository boards;
    private final SagaRepository sagas;
    private final EventPublisher publisher;

    public FinalizeBoardHandler(BoardRepository boards, SagaRepository sagas, EventPublisher publisher) {
        this.boards = boards;
        this.sagas = sagas;
        this.publisher = publisher;
    }

    @Transactional
    public String start(String boardId) {
        Board board = requireBoard(boardId);
        board.lock();
        boards.save(board);
        publishBoardEvents(board);

        String sagaId = UUID.randomUUID().toString();
        sagas.save(FinalizeBoardProcess.start(sagaId, boardId));
        publisher.publish("saga.validate.cmd", sagaId, "ValidateModel", boardId, new ValidateModel(sagaId, boardId));
        return sagaId;
    }

    @Transactional
    public void onModelValidated(String sagaId) {
        FinalizeBoardProcess saga = requireSaga(sagaId);
        saga.onModelValidated();
        sagas.save(saga);

        Board board = requireBoard(saga.boardId());
        BoardSnapshot snapshot = toSnapshot(board);
        publisher.publish("saga.export.cmd", sagaId, "GenerateExport", board.id(), new GenerateExport(sagaId, snapshot));
    }

    @Transactional
    public void onExportGenerated(String sagaId) {
        FinalizeBoardProcess saga = requireSaga(sagaId);
        saga.onExportGenerated();
        sagas.save(saga);

        Board board = requireBoard(saga.boardId());
        board.finalizeBoard();
        boards.save(board);
        publishBoardEvents(board);
    }

    @Transactional
    public void onFailed(String sagaId, String reason) {
        FinalizeBoardProcess saga = requireSaga(sagaId);
        saga.onFailed(reason);
        sagas.save(saga);

        // Compensation : on déverrouille le board pour qu'il redevienne modifiable
        Board board = requireBoard(saga.boardId());
        board.unlock();
        boards.save(board);
        publishBoardEvents(board);
    }

    private BoardSnapshot toSnapshot(Board board) {
        var notes = board.notes().stream()
                .map(n -> new BoardSnapshot.NoteData(n.id(), n.kind().name(), n.text()))
                .toList();
        var links = board.links().stream()
                .map(l -> new BoardSnapshot.LinkData(l.fromNoteId(), l.toNoteId()))
                .toList();
        return new BoardSnapshot(board.id(), board.name(), notes, links);
    }

    private void publishBoardEvents(Board board) {
        for (BoardEvent event : board.pullDomainEvents()) {
            publisher.publish("board.events", board.id(), event.getClass().getSimpleName(), board.id(), event);
        }
    }

    private Board requireBoard(String boardId) {
        return boards.findById(boardId)
                .orElseThrow(() -> new IllegalArgumentException("Board not found: " + boardId));
    }

    private FinalizeBoardProcess requireSaga(String sagaId) {
        return sagas.findById(sagaId)
                .orElseThrow(() -> new IllegalArgumentException("Saga not found: " + sagaId));
    }
}
