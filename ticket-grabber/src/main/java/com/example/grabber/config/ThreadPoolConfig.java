package com.example.grabber.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 抢购线程池配置
 *
 * @author Developer
 * @date 2024-01-01
 */
@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "grabber.thread-pool")
public class ThreadPoolConfig {

    /**
     * 核心线程数
     */
    private Integer coreSize = 5;

    /**
     * 最大线程数
     */
    private Integer maxSize = 20;

    /**
     * 队列容量
     */
    private Integer queueCapacity = 100;

    /**
     * 线程名称前缀
     */
    private String threadNamePrefix = "grabber-task-";

    /**
     * 创建抢购任务线程池
     */
    @Bean(name = "grabberTaskExecutor")
    public Executor grabberTaskExecutor() {
        log.info("Initializing Grabber ThreadPool: coreSize={}, maxSize={}, queueCapacity={}",
                coreSize, maxSize, queueCapacity);

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(coreSize);
        executor.setMaxPoolSize(maxSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix(threadNamePrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();

        return executor;
    }
}
