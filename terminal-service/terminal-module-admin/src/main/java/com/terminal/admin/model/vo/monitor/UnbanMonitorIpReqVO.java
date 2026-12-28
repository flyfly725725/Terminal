package com.terminal.admin.model.vo.monitor;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

/**
 * IP 解封请求。
 */
@Data
@ApiModel(value = "IP 解封请求")
public class UnbanMonitorIpReqVO {

    // 封禁记录 ID，提供时优先按记录解封
    @Positive(message = "封禁记录 ID 必须大于 0")
    private Long id;

    // 按 IP 解封时使用的地址
    @Size(max = 64, message = "IP 地址不能超过 64 个字符")
    private String ipAddress;
}
