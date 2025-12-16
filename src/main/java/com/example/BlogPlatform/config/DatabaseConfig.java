package com.example.BlogPlatform.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.example.BlogPlatform.repository")
public class DatabaseConfig {
    // Встроенная конфигурация Spring Boot обычно достаточна.
}
