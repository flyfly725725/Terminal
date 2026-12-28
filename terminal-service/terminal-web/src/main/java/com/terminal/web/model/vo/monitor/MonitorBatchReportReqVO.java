package com.terminal.web.model.vo.monitor;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * 监控批量上报请求。
 */
@Data
@Schema(description = "监控批量上报请求")
public class MonitorBatchReportReqVO {

    @NotBlank(message = "appCode 不能为空")
    private String appCode;

    @Size(max = 32, message = "sdkVersion 长度不能超过32")
    private String sdkVersion;

    @Size(max = 64, message = "releaseVersion 长度不能超过64")
    private String releaseVersion;

    private Long sentAt;

    @Valid
    @NotEmpty(message = "events 不能为空")
    @Size(max = 20, message = "单批事件不能超过20条")
    private List<MonitorEventReqVO> events;
}
