package com.terminal.monitor.config;

import com.terminal.monitor.service.MonitorIpBlacklistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 应用启动时恢复 IP 封禁缓存。
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class MonitorIpBlacklistWarmupRunner implements ApplicationRunner {

    // 全站 IP 封禁服务
    private final MonitorIpBlacklistService ipBlacklistService;

    /**
     * 尝试恢复封禁缓存，失败时记录原因并继续启动。
     *
     * @param args 应用启动参数
     */
    @Override
    public void run(ApplicationArguments args) {
        try {
            ipBlacklistService.warmupRedisBlacklist();
        } catch (RuntimeException e) {
            log.warn("IP 黑名单缓存预热失败", e);
        }
    }
}
