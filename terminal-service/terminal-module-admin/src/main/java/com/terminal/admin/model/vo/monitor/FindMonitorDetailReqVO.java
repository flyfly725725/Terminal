package com.terminal.admin.model.vo.monitor;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 监控详情查询请求。
 */
@Data
@Schema(description = "监控详情查询请求")
public class FindMonitorDetailReqVO {

    @NotNull(message = "监控记录ID不能为空")
    @Schema(description = "监控记录ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;
}
