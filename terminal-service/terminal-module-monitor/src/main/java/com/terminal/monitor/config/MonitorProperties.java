package com.terminal.monitor.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Data
@ConfigurationProperties(prefix = "monitor")
public class MonitorProperties {

    private boolean enabled = false;
    private int visitRetentionDays = 180;
    private int vitalRetentionDays = 90;
    private int errorRetentionDays = 90;
    private int heartbeatRetentionDays = 180;
    private int cleanupBatchSize = 1000;
    private IpLocation ipLocation = new IpLocation();
    private List<HeartbeatTarget> heartbeatTargets = new ArrayList<>();

    @Data
    public static class IpLocation {
        private boolean enabled = true;
        private String endpoint = "https://ipwho.is/{ip}?lang=zh-CN";
        private String fallbackEndpoint = "https://ipwhois.app/json/{ip}?lang=zh-CN";
        private int connectTimeoutMs = 2000;
        private int readTimeoutMs = 3000;
        private int cacheTtlSeconds = 86400;
        private int cacheMaxEntries = 10000;
    }

    /**
     * 站点心跳检测目标。
     */
    @Data
    public static class HeartbeatTarget {
        private String code;
        private String url;
    }
}
