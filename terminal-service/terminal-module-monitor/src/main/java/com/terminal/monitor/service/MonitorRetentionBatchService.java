package com.terminal.monitor.service;

import java.time.LocalDateTime;

public interface MonitorRetentionBatchService {
    /**
     * 分批删除截止时间前的访问日志。
     *
     * @param cutoff 过期截止时间
     * @param batchSize 批次数量
     * @return 本批次删除的记录数
     */
    int deleteVisitBatch(LocalDateTime cutoff, int batchSize);

    /**
     * 分批删除截止时间前的性能指标。
     *
     * @param cutoff 过期截止时间
     * @param batchSize 批次数量
     * @return 本批次删除的记录数
     */
    int deleteVitalBatch(LocalDateTime cutoff, int batchSize);

    /**
     * 分批删除截止时间前的错误日志。
     *
     * @param cutoff 过期截止时间
     * @param batchSize 批次数量
     * @return 本批次删除的记录数
     */
    int deleteErrorBatch(LocalDateTime cutoff, int batchSize);

    /**
     * 分批删除截止时间前的心跳记录。
     *
     * @param cutoff 过期截止时间
     * @param batchSize 批次数量
     * @return 本批次删除的记录数
     */
    int deleteHeartbeatBatch(LocalDateTime cutoff, int batchSize);
}
