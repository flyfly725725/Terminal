package com.terminal.monitor.service.impl;

import com.terminal.monitor.config.MonitorProperties;
import com.terminal.monitor.service.MonitorRetentionBatchService;
import com.terminal.monitor.service.MonitorRetentionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.function.IntSupplier;

@Service
public class MonitorRetentionServiceImpl implements MonitorRetentionService {

    private final MonitorProperties properties;
    private final MonitorRetentionBatchService batchService;

    public MonitorRetentionServiceImpl(MonitorProperties properties, MonitorRetentionBatchService batchService) {
        this.properties = properties;
        this.batchService = batchService;
    }

    /**
     * 根据各数据类型保留天数循环清理全部过期记录。
     *
     * @return 本次清理的过期记录总数
     */
    @Override
    public int cleanupExpiredData() {
        int batchSize = Math.max(100, Math.min(properties.getCleanupBatchSize(), 5000));
        int deleted = 0;
        LocalDateTime now = LocalDateTime.now();
        deleted += deleteAll(() -> batchService.deleteVisitBatch(
                now.minusDays(properties.getVisitRetentionDays()), batchSize), batchSize);
        deleted += deleteAll(() -> batchService.deleteVitalBatch(
                now.minusDays(properties.getVitalRetentionDays()), batchSize), batchSize);
        deleted += deleteAll(() -> batchService.deleteErrorBatch(
                now.minusDays(properties.getErrorRetentionDays()), batchSize), batchSize);
        deleted += deleteAll(() -> batchService.deleteHeartbeatBatch(
                now.minusDays(properties.getHeartbeatRetentionDays()), batchSize), batchSize);
        return deleted;
    }

    /**
     * 重复执行短事务批量删除，直到当前类型没有过期记录。
     *
     * @param deleteBatch 执行单批次删除的回调
     * @param batchSize 批次数量
     * @return 该类数据累计删除的记录数
     */
    private int deleteAll(IntSupplier deleteBatch, int batchSize) {
        int total = 0;
        int deleted;
        do {
            deleted = deleteBatch.getAsInt();
            total += deleted;
        } while (deleted == batchSize);
        return total;
    }
}
