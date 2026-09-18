package com.terminal.monitor.model.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorRequestContext {
    private String ipAddress;
    private String userAgent;
    private String userUuid;
    private LocalDateTime reportTime;
}
