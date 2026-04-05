package com.terminal.web.service;

import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.wiki.FindWikiArticlePreNextReqVO;
import com.terminal.web.model.vo.wiki.FindWikiCatalogListReqVO;

/**
 * ClassName: WikiService
 * Package: com.terminal.web.service
 * Description:
 *
 * @Author: Smile
 * @Create: 26-1-20 10:23
 * @Version 1.0
 */
public interface WikiService {
    Result findWikiList();

    Result findWikiCatalogList(FindWikiCatalogListReqVO findWikiCatalogListReqVO);

    Result findWikiArticlePreNext(FindWikiArticlePreNextReqVO findWikiArticlePreNextReqVO);
}
