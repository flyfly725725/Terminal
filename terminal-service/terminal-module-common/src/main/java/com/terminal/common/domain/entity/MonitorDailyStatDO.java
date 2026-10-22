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
 * 监控每日总体统计实体。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("monitor_daily_stat")
public class MonitorDailyStatDO {

    @TableId(type = IdType.AUTO)
    private Long id;
    private LocalDate statDate;
    private String appCode;
    private Long pvCount;
    private Long uvCount;
    private Long sessionCount;
    private Long loginUserCount;
    private Long errorCount;
    private Long errorUserCount;
    private BigDecimal fcpP75;
    private BigDecimal lcpP75;
    private BigDecimal inpP75;
    private BigDecimal clsP75;
    private BigDecimal ttfbP75;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
