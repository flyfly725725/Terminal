package com.terminal.web.model.vo.wiki;

import com.terminal.web.model.vo.article.FindPreNextArticleRspVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClassName: FindWikiArticlePreNextRspVO
 * Package: com.terminal.web.model.vo.wiki
 * Description:
 *
 * @Author: Smile
 * @Create: 26-1-25 21:39
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindWikiArticlePreNextRspVO {

    /**
     * 上一篇文�?
     */
    private FindPreNextArticleRspVO preArticle;

    /**
     * 下一篇文�?
     */
    private FindPreNextArticleRspVO nextArticle;
}
