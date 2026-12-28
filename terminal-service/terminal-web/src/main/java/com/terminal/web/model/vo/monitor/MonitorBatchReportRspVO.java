package com.terminal.web.model.vo.monitor;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "监控批量上报响应")
public class MonitorBatchReportRspVO {
    @Schema(description = "已受理事件数")
    private Integer accepted;
}
