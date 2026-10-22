package com.terminal.monitor.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 前端错误查询结果。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorErrorResult {
    private Long id;
    private String eventId;
    private String errorType;
    private String fingerprint;
    private String message;
    private String stackTrace;
    private String pagePath;
    private String sourceUrl;
    private String resourceUrl;
    private String componentName;
    private String requestMethod;
    private String requestPath;
    private Integer httpStatus;
    private String releaseVersion;
    private String visitorId;
    private String userUuid;
    private LocalDateTime reportTime;
}
