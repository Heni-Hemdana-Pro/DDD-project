package com.eventstorming.board.adapter.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataBoardRepository extends JpaRepository<BoardEntity, String> {
}
