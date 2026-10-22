package com.terminal.mp.service;

import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.article.MpArticleDetailReqVO;
import com.terminal.mp.model.vo.article.MpArticleListReqVO;

/**
 * 小程序文章 Service 接口
 */
public interface MpArticleService {

    /**
     * 查询文章分页列表。
     *
     * @param reqVO 小程序文章列表请求 VO
     * @return 文章列表
     */
    Result findArticlePageList(MpArticleListReqVO reqVO);

    /**
     * 获取文章详情。
     *
     * @param reqVO 小程序文章详情请求 VO
     * @return 文章详情
     */
    Result findArticleDetail(MpArticleDetailReqVO reqVO);
}
