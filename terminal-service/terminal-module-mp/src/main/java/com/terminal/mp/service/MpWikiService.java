package com.terminal.mp.service;

import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.wiki.MpWikiArticlePreNextReqVO;
import com.terminal.mp.model.vo.wiki.MpWikiCatalogListReqVO;

/**
 * 小程序知识库 Service 接口
 */
public interface MpWikiService {

    /**
     * 获取知识库列表。
     *
     * @return 知识库列表
     */
    Result findWikiList();

    /**
     * 获取知识库目录列表。
     *
     * @param reqVO 小程序知识库目录列表请求 VO
     * @return 目录列表
     */
    Result findWikiCatalogList(MpWikiCatalogListReqVO reqVO);

    /**
     * 获取知识库文章上下篇。
     *
     * @param reqVO 小程序知识库文章上下篇请求 VO
     * @return 上下篇文章
     */
    Result findWikiArticlePreNext(MpWikiArticlePreNextReqVO reqVO);
}
