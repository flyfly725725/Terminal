package com.terminal.admin.model.vo.monitor;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Size;

/**
 * IP 黑名单分页请求。
 */
@Data
@ApiModel(value = "IP 黑名单分页请求")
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
