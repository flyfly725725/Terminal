package com.terminal.admin.model.vo.feedback;

import com.terminal.common.model.BasePageQuery;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(value = "反馈分页查询请求")
public class FindFeedbackPageListReqVO extends BasePageQuery {

    @ApiModelProperty(value = "标题关键词")
    private String title;

    @ApiModelProperty(value = "反馈状态")
    private Integer status;
}
