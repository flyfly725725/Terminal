package com.terminal.admin.model.vo.feedback;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 新增反馈请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "新增反馈请求")
public class AddFeedbackReqVO {

    @NotBlank(message = "反馈标题不能为空")
    @Size(max = 120, message = "反馈标题不能超过120个字符")
    @Schema(description = "反馈标题", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @NotBlank(message = "反馈内容不能为空")
    @Size(max = 50000, message = "反馈内容不能超过50000个字符")
    @Schema(description = "Markdown 格式的反馈内容", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;
}
