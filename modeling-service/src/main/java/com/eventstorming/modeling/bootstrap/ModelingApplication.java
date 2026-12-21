package com.eventstorming.modeling.bootstrap;

import com.eventstorming.modeling.domain.ModelLinter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.eventstorming.modeling")
@EntityScan("com.eventstorming.modeling.adapter.persistence")
@EnableJpaRepositories("com.eventstorming.modeling.adapter.persistence")
public class ModelingApplication {

    public static void main(String[] args) {
        SpringApplication.run(ModelingApplication.class, args);
    }

    @Bean
    public ModelLinter modelLinter() {
        return new ModelLinter();
    }
}
