package com.terminal.monitor.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 访问归属地统计结果。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorVisitLocationResult {
    private String location;
    private Long visitCount;
}
