package com.terminal.web.model.vo.article;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClassName: FindPreNextArticleRspVO
 * Package: com.terminal.weblog.web.model.vo.article
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-24 23:44
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindPreNextArticleRspVO {

    /**
     * 文章 ID
     */
    private Long articleId;

    /**
     * 文章标题
     */
    private String articleTitle;

}
