package com.terminal.web.model.vo.comment;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 删除评论请求
 */
@Data
public class DeleteCommentReqVO {

    @NotNull(message = "评论不能为空")
    private Long id;
}
