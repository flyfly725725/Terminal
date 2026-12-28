package com.terminal.monitor.model.result;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * IP 黑名单列表记录。
 */
@Data
@Builder
public class MonitorIpBlacklistResult {

    // 封禁记录主键
    private Long id;

    // 封禁 IP 地址
    private String ipAddress;

    // IP 归属地
    private String location;

    // 封禁原因
    private String reason;

    // 封禁来源
    private String source;

    // 封禁状态：1 生效中，0 已解封，2 已过期
    private Integer status;

    // 过期时间，空值表示永久封禁
    private LocalDateTime expireTime;

    // 操作人名称
    private String operatorName;

    // 创建时间
    private LocalDateTime createTime;

    // 更新时间
    private LocalDateTime updateTime;
}
