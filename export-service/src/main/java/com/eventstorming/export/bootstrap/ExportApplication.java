package com.eventstorming.export.bootstrap;

import com.eventstorming.export.application.DiagramRenderer;
import com.eventstorming.export.application.GenerateExportHandler;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.eventstorming.export")
@EntityScan("com.eventstorming.export.adapter.persistence")
@EnableJpaRepositories("com.eventstorming.export.adapter.persistence")
public class ExportApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExportApplication.class, args);
    }

    @Bean
    public GenerateExportHandler generateExportHandler(DiagramRenderer renderer) {
        return new GenerateExportHandler(renderer);
    }
}
