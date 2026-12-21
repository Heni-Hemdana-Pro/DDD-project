package com.eventstorming.board.domain;

import java.util.Optional;

public interface BoardRepository {
    void save(Board board);
    Optional<Board> findById(String id);
}
