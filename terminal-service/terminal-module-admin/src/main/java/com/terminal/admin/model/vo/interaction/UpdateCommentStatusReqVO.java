package com.terminal.admin.model.vo.interaction;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 更新评论状态请求
 */
@Data
public class UpdateCommentStatusReqVO {

    @NotNull(message = "评论不能为空")
    private Long id;

    @NotNull(message = "评论状态不能为空")
    private Integer status;
}
