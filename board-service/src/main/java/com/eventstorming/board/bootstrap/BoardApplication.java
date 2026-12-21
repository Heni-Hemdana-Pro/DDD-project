package com.eventstorming.board.bootstrap;

import com.eventstorming.board.application.BoardCommandHandler;
import com.eventstorming.board.application.EventPublisher;
import com.eventstorming.board.application.FinalizeBoardHandler;
import com.eventstorming.board.application.SagaRepository;
import com.eventstorming.board.domain.BoardRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.eventstorming.board")
@EntityScan("com.eventstorming.board.adapter.persistence")
@EnableJpaRepositories("com.eventstorming.board.adapter.persistence")
public class BoardApplication {

    public static void main(String[] args) {
        SpringApplication.run(BoardApplication.class, args);
    }

    @Bean
    public BoardCommandHandler boardCommandHandler(BoardRepository boards, EventPublisher publisher) {
        return new BoardCommandHandler(boards, publisher);
    }

    @Bean
    public FinalizeBoardHandler finalizeBoardHandler(BoardRepository boards, SagaRepository sagas, EventPublisher publisher) {
        return new FinalizeBoardHandler(boards, sagas, publisher);
    }
}
