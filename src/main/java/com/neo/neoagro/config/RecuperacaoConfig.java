package com.neo.neoagro.config;

import org.springframework.context.annotation.*;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class RecuperacaoConfig {
    @Bean(name = "recuperacaoExecutor")
    ThreadPoolTaskExecutor recuperacaoExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1); executor.setMaxPoolSize(1); executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("recuperacao-");
        executor.setWaitForTasksToCompleteOnShutdown(true); executor.setAwaitTerminationSeconds(20);
        return executor;
    }
}
