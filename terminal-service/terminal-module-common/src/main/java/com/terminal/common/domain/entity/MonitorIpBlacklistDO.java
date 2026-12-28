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
 * IP 封禁记录。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("monitor_ip_blacklist")
public class MonitorIpBlacklistDO {

    // 封禁记录主键
    @TableId(type = IdType.AUTO)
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

    // 操作人 UUID
    private String operatorUuid;

    // 操作人名称
    private String operatorName;

    // 创建时间
    private LocalDateTime createTime;

    // 更新时间
    private LocalDateTime updateTime;
}
