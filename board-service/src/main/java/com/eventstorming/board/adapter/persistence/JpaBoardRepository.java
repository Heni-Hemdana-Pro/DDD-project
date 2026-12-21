package com.eventstorming.board.adapter.persistence;

import com.eventstorming.board.domain.Board;
import com.eventstorming.board.domain.BoardRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaBoardRepository implements BoardRepository {

    private final SpringDataBoardRepository jpa;

    public JpaBoardRepository(SpringDataBoardRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void save(Board board) {
        jpa.save(toEntity(board));
    }

    @Override
    public Optional<Board> findById(String id) {
        return jpa.findById(id).map(this::toDomain);
    }

    private BoardEntity toEntity(Board board) {
        List<NoteEntity> notes = board.notes().stream()
                .map(n -> new NoteEntity(n.id(), n.kind().name(), n.text()))
                .toList();
        List<LinkEntity> links = board.links().stream()
                .map(l -> new LinkEntity(l.fromNoteId(), l.toNoteId()))
                .toList();
        return new BoardEntity(board.id(), board.name(), board.status().name(), notes, links);
    }

    private Board toDomain(BoardEntity entity) {
        List<Board.Note> notes = entity.getNotes().stream()
                .map(n -> new Board.Note(n.getId(), Board.NoteKind.valueOf(n.getKind()), n.getText()))
                .toList();
        List<Board.Link> links = entity.getLinks().stream()
                .map(l -> new Board.Link(l.getFromNoteId(), l.getToNoteId()))
                .toList();
        return Board.rehydrate(entity.getId(), entity.getName(), Board.Status.valueOf(entity.getStatus()), notes, links);
    }
}
