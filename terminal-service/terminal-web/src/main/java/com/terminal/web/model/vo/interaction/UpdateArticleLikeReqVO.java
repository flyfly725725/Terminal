package com.terminal.web.model.vo.interaction;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 更新文章点赞状态请求
 */
@Data
public class UpdateArticleLikeReqVO {

    @NotNull(message = "文章不能为空")
    private Long articleId;

    @NotNull(message = "点赞状态不能为空")
    private Boolean isLiked;
}
