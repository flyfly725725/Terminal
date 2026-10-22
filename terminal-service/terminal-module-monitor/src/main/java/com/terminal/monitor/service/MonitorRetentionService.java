package com.terminal.monitor.service;

public interface MonitorRetentionService {
    /**
     * 按各类数据的保留期限清理全部过期监控数据。
     *
     * @return 本次清理的过期记录总数
     */
    int cleanupExpiredData();
}
