package com.terminal.monitor.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 逐小时流量统计结果。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorHourlyTrafficResult {
    private Integer hour;
    private Long pvCount;
}
