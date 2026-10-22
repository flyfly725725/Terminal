package com.terminal.admin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * ClassName: ThreadPoolConfig
 * Package: com.terminal.weblog.admin.config
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-26 22:13
 * @Version 1.0
 */

@Configuration
@EnableAsync
public class ThreadPoolConfig {

    /**
     * 配置后台异步任务执行线程池。
     *
     * @return 异步任务线程池
     */
    @Bean
    public ThreadPoolTaskExecutor threadPoolTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 核心线程数
        executor.setCorePoolSize(10);
        // 最大线程数
        executor.setMaxPoolSize(20);
        // 队列容量
        executor.setQueueCapacity(100);
        // 线程名前缀
        executor.setThreadNamePrefix("blogThreadPool-");
        executor.initialize();
        return executor;
    }

}
