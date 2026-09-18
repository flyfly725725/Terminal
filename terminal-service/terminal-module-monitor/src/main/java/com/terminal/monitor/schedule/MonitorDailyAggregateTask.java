package com.terminal.monitor.schedule;

import com.terminal.monitor.config.MonitorProperties;
import com.terminal.monitor.service.MonitorAggregateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Slf4j
public class MonitorDailyAggregateTask {

    private final MonitorProperties properties;
    private final MonitorAggregateService aggregateService;

    public MonitorDailyAggregateTask(MonitorProperties properties, MonitorAggregateService aggregateService) {
        this.properties = properties;
        this.aggregateService = aggregateService;
    }

    /**
     * 每日聚合前一天的监控原始数据，生成总体和页面维度统计。
     */
    @Scheduled(cron = "0 10 1 * * ?")
    public void aggregateYesterday() {
        if (!properties.isEnabled()) {
            return;
        }
        LocalDate statDate = LocalDate.now().minusDays(1);
        aggregateService.aggregate(statDate);
        log.info("监控日聚合完成, statDate: {}", statDate);
    }
}
