package com.terminal.admin.model.vo.feedback;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 新增反馈请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "新增反馈请求")
public class AddFeedbackReqVO {

    @NotBlank(message = "反馈标题不能为空")
    @Size(max = 120, message = "反馈标题不能超过120个字符")
    @ApiModelProperty(value = "反馈标题", required = true)
    private String title;

    @NotBlank(message = "反馈内容不能为空")
    @Size(max = 50000, message = "反馈内容不能超过50000个字符")
    @ApiModelProperty(value = "Markdown 格式的反馈内容", required = true)
    private String content;
}
