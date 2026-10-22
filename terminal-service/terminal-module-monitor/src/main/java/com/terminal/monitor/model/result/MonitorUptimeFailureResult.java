package com.terminal.monitor.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 心跳故障记录。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorUptimeFailureResult {
    private Long id;
    private String targetCode;
    private String targetUrl;
    private Integer statusCode;
    private Integer responseTimeMs;
    private String errorMessage;
    private LocalDateTime checkTime;
}
