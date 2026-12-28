package com.terminal.admin.model.vo.monitor;

import com.terminal.common.model.BasePageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 监控查询请求。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "监控查询请求")
public class FindMonitorReqVO extends BasePageQuery {

    @Schema(description = "应用编码")
    private String appCode;

    @Schema(description = "发布版本")
    private String releaseVersion;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "错误类型")
    private String errorType;

    @Schema(description = "搜索关键字")
    private String keyword;
}
