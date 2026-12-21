package com.eventstorming.modeling.adapter.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataNoteViewRepository extends JpaRepository<NoteViewEntity, String> {
    List<NoteViewEntity> findByBoardId(String boardId);
}
