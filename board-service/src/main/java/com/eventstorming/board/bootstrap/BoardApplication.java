package com.eventstorming.board.bootstrap;

import com.eventstorming.board.application.BoardCommandHandler;
import com.eventstorming.board.application.EventPublisher;
import com.eventstorming.board.application.FinalizeBoardHandler;
import com.eventstorming.board.application.SagaRepository;
import com.eventstorming.board.domain.BoardRepository;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.eventstorming.board")
@EnableScheduling
@EntityScan("com.eventstorming.board.adapter.persistence")
@EnableJpaRepositories("com.eventstorming.board.adapter.persistence")
@OpenAPIDefinition(info = @Info(
        title = "Board Service API",
        version = "v1",
        description = "Create event-storming boards, edit their notes and links, and finalize boards."
))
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
