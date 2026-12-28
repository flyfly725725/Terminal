package com.terminal.mp.model.vo.article;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

/**
 * 小程序文章详情请求 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "小程序文章详情请求 VO")
public class MpArticleDetailReqVO {

    /**
     * 文章 ID
     */
    @NotNull(message = "文章ID不能为空")
    private Long articleId;
}
