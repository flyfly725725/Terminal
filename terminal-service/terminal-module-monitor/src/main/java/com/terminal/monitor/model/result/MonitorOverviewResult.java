package com.terminal.monitor.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 监控概览查询结果。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorOverviewResult {
    private Long pvCount;
    private Long uvCount;
    private Long sessionCount;
    private Long loginUserCount;
    private Long errorCount;
    private BigDecimal errorRate;
    private BigDecimal lcpP75;
    private BigDecimal inpP75;
    private BigDecimal clsP75;
    private BigDecimal uptimeRate;
}
