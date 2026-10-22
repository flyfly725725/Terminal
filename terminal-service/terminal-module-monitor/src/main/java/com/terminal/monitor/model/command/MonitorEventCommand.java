package com.terminal.monitor.model.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 监控事件采集命令。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorEventCommand {
    private String eventId;
    private String pageViewId;
    private String sessionId;
    private String visitorId;
    private String type;
    private Long clientTime;
    private String pagePath;
    private String pageType;
    private String contentId;
    private String referrerPath;
    private String metricName;
    private BigDecimal metricValue;
    private String metricRating;
    private String navigationType;
    private String errorType;
    private String message;
    private String stack;
    private String sourceUrl;
    private String resourceUrl;
    private String resourceType;
    private String componentName;
    private String lifecycleHook;
    private Integer lineNumber;
    private Integer columnNumber;
    private String requestMethod;
    private String requestPath;
    private Integer httpStatus;
}
