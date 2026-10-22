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
 * 站点心跳记录实体。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("monitor_heartbeat")
public class MonitorHeartbeatDO {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String targetCode;
    private String targetUrl;
    private Boolean isUp;
    private Integer statusCode;
    private Integer responseTimeMs;
    private LocalDateTime sslExpireTime;
    private String errorMessage;
    private LocalDateTime checkTime;
    private LocalDateTime createTime;
}
