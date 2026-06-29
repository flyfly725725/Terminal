package com.terminal.mp.model.vo.wiki;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 小程序知识库文章上下篇请求 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "小程序知识库文章上下篇请求 VO")
public class MpWikiArticlePreNextReqVO {

    /**
     * 当前文章 ID
     */
    @NotNull(message = "文章ID不能为空")
    private Long articleId;

    /**
     * 知识库 ID
     */
    @NotNull(message = "知识库ID不能为空")
    private Long id;
}
