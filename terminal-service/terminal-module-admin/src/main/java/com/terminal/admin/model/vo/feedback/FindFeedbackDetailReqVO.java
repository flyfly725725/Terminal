package com.terminal.admin.model.vo.feedback;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 查询反馈详情请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "查询反馈详情请求")
public class FindFeedbackDetailReqVO {

    @NotNull(message = "反馈不能为空")
    @ApiModelProperty(value = "反馈 ID", required = true)
    private Long id;
}
