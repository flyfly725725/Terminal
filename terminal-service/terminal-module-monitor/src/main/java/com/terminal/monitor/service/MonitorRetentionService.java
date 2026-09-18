package com.terminal.monitor.service;

public interface MonitorRetentionService {
    /**
     * 按各类数据的保留期限清理全部过期监控数据。
     */
    int cleanupExpiredData();
}
