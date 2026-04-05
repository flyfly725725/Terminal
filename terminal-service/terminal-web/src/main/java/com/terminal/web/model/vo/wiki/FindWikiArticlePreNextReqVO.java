package com.terminal.web.model.vo.wiki;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * ClassName: FindWikiArticlePreNextReqVO
 * Package: com.terminal.web.model.vo.wiki
 * Description:
 *
 * @Author: Smile
 * @Create: 26-1-25 21:37
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindWikiArticlePreNextReqVO {

    /**
     * 当前文章 ID
     */
    @NotNull(message = "文章id不能为空")
    private Long articleId;

    /**
     * 知识库ID
     */
    @NotNull(message = "知识库id不能为空")
    private Long id;
}
