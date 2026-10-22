package com.terminal.monitor.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 心跳耗时趋势结果。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorUptimeTrendResult {
    private LocalDateTime time;
    private BigDecimal averageResponseTime;
    private Long checkCount;
}
