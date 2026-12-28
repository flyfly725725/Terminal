package com.terminal.web.model.vo.comment;

import com.terminal.common.model.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

/**
 * 评论回复分页请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FindCommentReplyPageListReqVO extends BasePageQuery {

    @NotNull(message = "根评论不能为空")
    private Long rootId;
}
