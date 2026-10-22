package com.terminal.monitor.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 访问明细查询结果。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorVisitResult {
    private Long id;
    private String userUuid;
    private String nickName;
    private String visitorId;
    private String sessionId;
    private String pageType;
    private String pageTitle;
    private String pagePath;
    private String referrerPath;
    private String ipAddress;
    private String location;
    private String userAgent;
    private String browserType;
    private Boolean isBot;
    private String releaseVersion;
    private LocalDateTime reportTime;
}
