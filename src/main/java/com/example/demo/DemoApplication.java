package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Aplicación principal del Acortador de Enlaces.
 * 
 * ARQUITECTURA HEXAGONAL:
 * - Domain: Entidades y puertos (interfaces independientes del framework)
 * - Application: Casos de uso y servicios de negocio
 * - Infrastructure: Adaptadores (REST, JPA, MongoDB, Redis)
 * 
 * TECNOLOGÍAS:
 * - Java 21
 * - Spring Boot 4.0.6
 * - MySQL (JPA/Hibernate)
 * - MongoDB
 * - Redis
 * - Procesamiento Asincrónico (CompletableFuture + @Async)
 */
@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.example.demo.infrastructure.adapters.output.persistence.mysql")
@EnableMongoRepositories(basePackages = "com.example.demo.infrastructure.adapters.output.persistence.mongodb")
public class DemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

}
