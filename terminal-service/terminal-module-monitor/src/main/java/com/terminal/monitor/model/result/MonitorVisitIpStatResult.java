package com.terminal.monitor.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 访问 IP 统计结果。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorVisitIpStatResult {
    private String ipAddress;
    private String location;
    private Long visitCount;
}
