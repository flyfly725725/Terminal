package com.terminal.admin.model.vo.monitor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 监控详情查询请求。
 */
@Data
@ApiModel(value = "监控详情查询请求")
public class FindMonitorDetailReqVO {

    @NotNull(message = "监控记录ID不能为空")
    @ApiModelProperty(value = "监控记录ID", required = true)
    private Long id;
}
