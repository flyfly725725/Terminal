package com.terminal.admin.model.vo.feedback;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

/**
 * 删除反馈请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "删除反馈请求")
public class DeleteFeedbackReqVO {

    @NotNull(message = "反馈不能为空")
    @Schema(description = "反馈 ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;
}
