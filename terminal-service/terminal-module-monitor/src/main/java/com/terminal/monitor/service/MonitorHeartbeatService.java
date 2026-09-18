package com.terminal.monitor.service;

public interface MonitorHeartbeatService {
    /**
     * 检查配置中的全部站点目标并保存心跳结果。
     */
    void checkConfiguredTargets();
}
