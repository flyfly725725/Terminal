package com.terminal.common.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户页面访问日志实体。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("monitor_user_visit_log")
public class MonitorUserVisitLogDO {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String eventId;
    private String pageViewId;
    private String appCode;
    private String releaseVersion;
    private String sdkVersion;
    private String visitorId;
    private String sessionId;
    private String userUuid;
    @TableField("user_name")
    private String nickName;
    private String pageType;
    private String contentId;
    private String pagePath;
    private String pageTitle;
    private String referrerPath;
    private String ipAddress;
    private String location;
    private String userAgent;
    private Boolean isBot;
    private LocalDateTime clientTime;
    private Boolean clientTimeUntrusted;
    private LocalDateTime reportTime;
    private LocalDateTime createTime;
}
