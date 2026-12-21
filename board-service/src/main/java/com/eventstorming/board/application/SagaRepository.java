package com.eventstorming.board.application;

import java.util.Optional;

public interface SagaRepository {
    void save(FinalizeBoardProcess saga);
    Optional<FinalizeBoardProcess> findById(String id);
}
