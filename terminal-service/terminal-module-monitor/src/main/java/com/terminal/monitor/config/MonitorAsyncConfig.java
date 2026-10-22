package com.terminal.monitor.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@Slf4j
public class MonitorAsyncConfig {

    /**
     * 创建隔离的监控异步执行器，避免采集写入阻塞业务请求线程。
     *
     * @return 异步任务线程池
     */
    @Bean("monitorTaskExecutor")
    public ThreadPoolTaskExecutor monitorTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("monitor-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(10);
        executor.setRejectedExecutionHandler((task, pool) -> log.warn(
                "监控异步队列已满，丢弃当前批次, active: {}, queued: {}",
                pool.getActiveCount(), pool.getQueue().size()));
        executor.initialize();
        return executor;
    }
}
