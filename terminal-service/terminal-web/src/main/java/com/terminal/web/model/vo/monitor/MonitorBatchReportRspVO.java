package com.terminal.web.model.vo.monitor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "监控批量上报响应")
public class MonitorBatchReportRspVO {
    @ApiModelProperty(value = "已受理事件数")
    private Integer accepted;
}
