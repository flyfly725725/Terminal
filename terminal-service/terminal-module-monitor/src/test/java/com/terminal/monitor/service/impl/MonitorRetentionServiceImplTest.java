package com.terminal.monitor.service.impl;

import com.terminal.monitor.config.MonitorProperties;
import com.terminal.monitor.service.MonitorRetentionBatchService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MonitorRetentionServiceImplTest {

    /**
     * 验证保留策略会循环删除各类过期数据直到批次为空。
     */
    @Test
    void shouldDeleteUntilLastPartialBatch() {
        MonitorProperties properties = new MonitorProperties();
        properties.setCleanupBatchSize(100);
        MonitorRetentionBatchService batchService = mock(MonitorRetentionBatchService.class);
        when(batchService.deleteVisitBatch(any(LocalDateTime.class), eq(100))).thenReturn(100, 20);
        when(batchService.deleteVitalBatch(any(LocalDateTime.class), eq(100))).thenReturn(0);
        when(batchService.deleteErrorBatch(any(LocalDateTime.class), eq(100))).thenReturn(0);
        when(batchService.deleteHeartbeatBatch(any(LocalDateTime.class), eq(100))).thenReturn(0);

        MonitorRetentionServiceImpl service = new MonitorRetentionServiceImpl(properties, batchService);

        assertEquals(120, service.cleanupExpiredData());
    }
}
