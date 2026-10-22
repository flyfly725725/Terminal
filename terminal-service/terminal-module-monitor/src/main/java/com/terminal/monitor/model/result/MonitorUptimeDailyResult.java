package com.terminal.monitor.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 每日可用性状态结果。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorUptimeDailyResult {
    private LocalDate date;
    private String status;
    private String description;
}
