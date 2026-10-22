package com.terminal.common.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 前端错误日志实体。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("monitor_error")
public class MonitorErrorDO {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String eventId;
    private String pageViewId;
    private String appCode;
    private String releaseVersion;
    private String sessionId;
    private String visitorId;
    private String userUuid;
    private String fingerprint;
    private String errorType;
    private String message;
    private String stackTrace;
    private String pagePath;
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
    private String ipAddress;
    private String userAgent;
    private LocalDateTime clientTime;
    private LocalDateTime reportTime;
    private LocalDateTime createTime;
}
