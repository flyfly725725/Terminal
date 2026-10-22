package com.terminal.monitor.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 站点可用性查询结果。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorUptimeResult {
    private String targetCode;
    private BigDecimal uptimeRate;
    private Integer latestStatusCode;
    private Integer latestResponseTimeMs;
    private LocalDateTime sslExpireTime;
    private LocalDateTime latestCheckTime;
}
