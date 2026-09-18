package com.terminal.monitor.schedule;

import com.terminal.monitor.config.MonitorProperties;
import com.terminal.monitor.service.MonitorHeartbeatService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MonitorHeartbeatTask {

    private final MonitorProperties properties;
    private final MonitorHeartbeatService heartbeatService;

    public MonitorHeartbeatTask(MonitorProperties properties, MonitorHeartbeatService heartbeatService) {
        this.properties = properties;
        this.heartbeatService = heartbeatService;
    }

    /**
     * 定时检查已配置监控目标的可用性。
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void checkTargets() {
        if (properties.isEnabled()) {
            heartbeatService.checkConfiguredTargets();
        }
    }
}
