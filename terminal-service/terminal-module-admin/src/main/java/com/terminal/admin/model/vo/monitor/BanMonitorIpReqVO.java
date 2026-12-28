package com.terminal.admin.model.vo.monitor;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * IP 封禁请求。
 */
@Data
@Schema(description = "IP 封禁请求")
public class BanMonitorIpReqVO {

    // 封禁 IP 地址
    @NotBlank(message = "IP 地址不能为空")
    @Size(max = 64, message = "IP 地址不能超过 64 个字符")
    private String ipAddress;

    // 封禁分钟数，空值或非正数表示永久封禁
    @Max(value = 5256000, message = "封禁时长不能超过 5256000 分钟")
    private Integer durationMinutes;

    // 封禁原因
    @Size(max = 255, message = "封禁原因不能超过 255 个字符")
    private String reason;
}
