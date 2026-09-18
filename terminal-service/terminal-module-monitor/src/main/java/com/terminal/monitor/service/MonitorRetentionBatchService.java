package com.terminal.monitor.service;

import java.time.LocalDateTime;

public interface MonitorRetentionBatchService {
    /**
     * 分批删除截止时间前的访问日志。
     */
    int deleteVisitBatch(LocalDateTime cutoff, int batchSize);

    /**
     * 分批删除截止时间前的性能指标。
     */
    int deleteVitalBatch(LocalDateTime cutoff, int batchSize);

    /**
     * 分批删除截止时间前的错误日志。
     */
    int deleteErrorBatch(LocalDateTime cutoff, int batchSize);

    /**
     * 分批删除截止时间前的心跳记录。
     */
    int deleteHeartbeatBatch(LocalDateTime cutoff, int batchSize);
}
