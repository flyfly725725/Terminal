package com.terminal.monitor.model.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 监控批次采集命令。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorBatchCommand {
    private String appCode;
    private String sdkVersion;
    private String releaseVersion;
    private Long sentAt;
    private List<MonitorEventCommand> events;
    private MonitorRequestContext context;
}
