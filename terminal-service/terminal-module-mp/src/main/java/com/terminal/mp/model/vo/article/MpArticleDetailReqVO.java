package com.terminal.mp.model.vo.article;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 小程序文章详情请求 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "小程序文章详情请求 VO")
public class MpArticleDetailReqVO {

    /**
     * 文章 ID
     */
    @NotNull(message = "文章ID不能为空")
    private Long articleId;
}
