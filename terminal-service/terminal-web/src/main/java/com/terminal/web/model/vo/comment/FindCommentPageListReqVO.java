package com.terminal.web.model.vo.comment;

import com.terminal.common.model.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

/**
 * 评论分页请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FindCommentPageListReqVO extends BasePageQuery {

    @NotNull(message = "文章不能为空")
    private Long articleId;
}
