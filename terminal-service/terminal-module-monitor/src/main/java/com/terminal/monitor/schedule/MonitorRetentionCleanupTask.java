package com.terminal.monitor.schedule;

import com.terminal.monitor.config.MonitorProperties;
import com.terminal.monitor.service.MonitorRetentionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MonitorRetentionCleanupTask {

    private final MonitorProperties properties;
    private final MonitorRetentionService retentionService;

    public MonitorRetentionCleanupTask(MonitorProperties properties, MonitorRetentionService retentionService) {
        this.properties = properties;
        this.retentionService = retentionService;
    }

    /**
     * 按保留策略分批清理过期监控原始数据。
     */
    @Scheduled(cron = "0 30 2 * * ?")
    public void cleanup() {
        if (!properties.isEnabled()) {
            return;
        }
        int deleted = retentionService.cleanupExpiredData();
        log.info("监控过期数据清理完成, deleted: {}", deleted);
    }
}
