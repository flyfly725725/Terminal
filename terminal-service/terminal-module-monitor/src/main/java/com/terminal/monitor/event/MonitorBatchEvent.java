package com.terminal.monitor.event;

import com.terminal.monitor.model.command.MonitorBatchCommand;
import lombok.Value;

/**
 * 监控事件批次。
 */
@Value
public class MonitorBatchEvent {
    String batchId;
    MonitorBatchCommand command;
}
