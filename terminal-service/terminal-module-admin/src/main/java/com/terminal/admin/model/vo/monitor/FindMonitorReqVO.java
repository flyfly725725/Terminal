package com.terminal.admin.model.vo.monitor;

import com.terminal.common.model.BasePageQuery;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 监控查询请求。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "监控查询请求")
public class FindMonitorReqVO extends BasePageQuery {

    @ApiModelProperty(value = "应用编码")
    private String appCode;

    @ApiModelProperty(value = "发布版本")
    private String releaseVersion;

    @ApiModelProperty(value = "开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "结束时间")
    private LocalDateTime endTime;

    @ApiModelProperty(value = "错误类型")
    private String errorType;

    @ApiModelProperty(value = "搜索关键字")
    private String keyword;
}
