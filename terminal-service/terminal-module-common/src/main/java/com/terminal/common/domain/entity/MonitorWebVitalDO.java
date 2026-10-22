package com.terminal.common.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 页面性能指标实体。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("monitor_web_vital")
public class MonitorWebVitalDO {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String eventId;
    private String pageViewId;
    private String appCode;
    private String releaseVersion;
    private String sessionId;
    private String visitorId;
    private String pagePath;
    private String metricName;
    private BigDecimal metricValue;
    private String metricRating;
    private String navigationType;
    private LocalDateTime clientTime;
    private LocalDateTime reportTime;
    private LocalDateTime createTime;
}
