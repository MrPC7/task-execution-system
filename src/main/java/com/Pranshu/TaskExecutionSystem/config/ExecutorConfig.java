package com.Pranshu.TaskExecutionSystem.config;


import com.Pranshu.TaskExecutionSystem.model.TaskWrapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.BlockingDeque;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingDeque;

@Configuration
public class ExecutorConfig {
    @Value("${task.worker-pool-size}")
    private int workerPoolSize;

    @Bean
    public ExecutorService taskExecutor(){
        return Executors.newFixedThreadPool(workerPoolSize);
    }

    @Bean
    public BlockingDeque<TaskWrapper> taskQueue(){
        return new LinkedBlockingDeque<>();
    }
}
