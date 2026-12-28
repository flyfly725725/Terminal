package com.terminal.web.model.vo.interaction;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 更新文章收藏状态请求
 */
@Data
public class UpdateArticleFavoriteReqVO {

    @NotNull(message = "文章不能为空")
    private Long articleId;

    @NotNull(message = "收藏状态不能为空")
    private Boolean isFavorited;
}
