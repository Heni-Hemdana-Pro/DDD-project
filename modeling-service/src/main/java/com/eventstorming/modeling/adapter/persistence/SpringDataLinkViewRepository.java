package com.eventstorming.modeling.adapter.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataLinkViewRepository extends JpaRepository<LinkViewEntity, Long> {
    List<LinkViewEntity> findByBoardId(String boardId);
}
