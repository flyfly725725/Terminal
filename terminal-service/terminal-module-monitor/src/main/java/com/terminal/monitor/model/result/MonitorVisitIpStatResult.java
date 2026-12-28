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
    // IP 当前是否处于封禁状态
    private Boolean isBanned;
    private String location;
    private Long visitCount;
}
