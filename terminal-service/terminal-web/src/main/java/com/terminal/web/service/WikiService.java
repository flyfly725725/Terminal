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
    /**
     * 获取知识库列表。
     *
     * @return 响应参数工具类
     */
    Result findWikiList();

    /**
     * 获取知识库目录列表。
     *
     * @param findWikiCatalogListReqVO 知识库目录查询请求
     * @return 响应参数工具类
     */
    Result findWikiCatalogList(FindWikiCatalogListReqVO findWikiCatalogListReqVO);

    /**
     * 读取知识库当前文章前后的相邻目录文章。
     *
     * @param findWikiArticlePreNextReqVO 知识库文章上下篇查询请求
     * @return 响应参数工具类
     */
    Result findWikiArticlePreNext(FindWikiArticlePreNextReqVO findWikiArticlePreNextReqVO);
}
