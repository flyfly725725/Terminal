package com.terminal.web.model.vo.monitor;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 监控批量上报请求。
 */
@Data
@ApiModel(value = "监控批量上报请求")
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
