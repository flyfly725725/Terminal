package com.terminal.admin.model.vo.interaction;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 管理端删除评论请求
 */
@Data
public class DeleteManageCommentReqVO {

    @NotNull(message = "评论不能为空")
    private Long id;
}
