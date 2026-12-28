package com.terminal.admin.model.vo.feedback;

import com.terminal.common.model.BasePageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 反馈分页查询请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "反馈分页查询请求")
public class FindFeedbackPageListReqVO extends BasePageQuery {

    @Schema(description = "标题关键词")
    private String title;

    @Schema(description = "反馈状态")
    private Integer status;
}
