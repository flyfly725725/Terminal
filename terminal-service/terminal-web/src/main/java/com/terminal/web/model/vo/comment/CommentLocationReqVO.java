package com.terminal.web.model.vo.comment;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 通知目标评论定位请求。
 */
@Data
public class CommentLocationReqVO {
    @NotNull(message = "文章不能为空")
    private Long articleId;
    @NotNull(message = "评论不能为空")
    private Long commentId;
}
