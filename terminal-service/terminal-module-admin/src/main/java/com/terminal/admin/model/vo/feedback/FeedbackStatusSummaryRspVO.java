package com.terminal.admin.model.vo.feedback;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 反馈状态汇总响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "反馈状态汇总响应")
public class FeedbackStatusSummaryRspVO {

    private Long total;

    private Long pending;

    private Long processing;

    private Long completed;

    private Long closed;
}
