package com.terminal.monitor.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorDailyTrendResult {
    private LocalDate date;
    private Long pvCount;
    private Long uvCount;
    private Long sessionCount;
    private Long errorCount;
}
