package com.terminal.common.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 监控页面每日统计实体。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("monitor_route_daily_stat")
public class MonitorRouteDailyStatDO {

    @TableId(type = IdType.AUTO)
    private Long id;
    private LocalDate statDate;
    private String appCode;
    private String pagePath;
    private String pagePathHash;
    private String pageTitle;
    private Long pvCount;
    private Long uvCount;
    private Long errorCount;
    private BigDecimal lcpP75;
    private BigDecimal inpP75;
    private BigDecimal clsP75;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
