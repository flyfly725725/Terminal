package com.terminal.admin.model.vo.monitor;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * IP 黑名单分页请求。
 */
@Data
@Schema(description = "IP 黑名单分页请求")
public class FindMonitorIpBlacklistReqVO {

    // IP 地址搜索词
    @Size(max = 64, message = "IP 搜索词不能超过 64 个字符")
    private String ipAddress;

    // 封禁状态，空值查询全部
    @Min(value = 0, message = "封禁状态不合法")
    @Max(value = 2, message = "封禁状态不合法")
    private Integer status;

    // 当前页码
    private Long current = 1L;

    // 每页条数
    private Long size = 10L;
}
