package com.terminal.monitor.event;

import com.terminal.monitor.model.command.MonitorBatchCommand;
import lombok.Value;

@Value
public class MonitorBatchEvent {
    String batchId;
    MonitorBatchCommand command;
}
