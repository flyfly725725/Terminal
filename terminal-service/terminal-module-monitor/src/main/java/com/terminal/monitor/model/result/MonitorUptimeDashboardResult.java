package com.terminal.monitor.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 站点可用性页面数据。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorUptimeDashboardResult {
    private BigDecimal uptimeRate;
    private LocalDateTime sslExpireTime;
    private List<MonitorUptimeResult> targets;
    private List<MonitorUptimeDailyResult> dailyStatus;
    private List<MonitorUptimeTrendResult> responseTrend;
    private List<MonitorUptimeFailureResult> failureRecords;
}
