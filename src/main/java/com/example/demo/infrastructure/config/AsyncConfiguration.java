package com.example.demo.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import java.util.concurrent.Executor;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Configuración para habilitar procesamiento asincrónico con @Async.
 * 
 * CONCURRENCIA:
 * Define un ThreadPool con:
 * - Core threads: 10 (threads mínimos siempre activos)
 * - Max threads: 50 (máximo threads permitidos)
 * - Queue capacity: 200 (tamaño de la cola de espera)
 * - Keep alive: 60 segundos (tiempo que espera un thread antes de finalizar)
 * 
 * Esto permite manejar múltiples operaciones de I/O sin bloqueos.
 */
@Configuration
@EnableAsync
public class AsyncConfiguration {

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(50);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("link-async-");
        executor.setKeepAliveSeconds(60);
        executor.initialize();
        return executor;
    }
}
