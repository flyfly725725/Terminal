package com.terminal.monitor.model.query;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 监控查询条件。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorQuery {
    private String appCode;
    private String releaseVersion;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String errorType;
    private String keyword;
    private Long id;
    private Long current;
    private Long size;
}
