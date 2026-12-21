package com.eventstorming.board.adapter.persistence;

import com.eventstorming.board.application.FinalizeBoardProcess;
import com.eventstorming.board.application.SagaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaSagaRepository implements SagaRepository {

    private final SpringDataSagaRepository jpa;

    public JpaSagaRepository(SpringDataSagaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void save(FinalizeBoardProcess saga) {
        jpa.save(new SagaEntity(saga.id(), saga.boardId(), saga.state().name(), saga.reason()));
    }

    @Override
    public Optional<FinalizeBoardProcess> findById(String id) {
        return jpa.findById(id)
                .map(e -> FinalizeBoardProcess.rehydrate(
                        e.getId(), e.getBoardId(), FinalizeBoardProcess.State.valueOf(e.getState()), e.getReason()));
    }
}
