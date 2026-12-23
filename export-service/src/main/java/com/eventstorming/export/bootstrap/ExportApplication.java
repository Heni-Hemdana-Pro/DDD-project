package com.eventstorming.export.bootstrap;

import com.eventstorming.export.application.DiagramRenderer;
import com.eventstorming.export.application.GenerateExportHandler;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.eventstorming.export")
@EntityScan("com.eventstorming.export.adapter.persistence")
@EnableJpaRepositories("com.eventstorming.export.adapter.persistence")
@OpenAPIDefinition(info = @Info(
        title = "Export Service API",
        version = "v1",
        description = "Retrieve generated Mermaid diagrams for event-storming boards."
))
public class ExportApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExportApplication.class, args);
    }

    @Bean
    public GenerateExportHandler generateExportHandler(DiagramRenderer renderer) {
        return new GenerateExportHandler(renderer);
    }
}
