package com.terminal.web.service;

import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.article.FindArticleDetailReqVO;
import com.terminal.web.model.vo.article.FindIndexArticlePageListReqVO;
import com.terminal.web.model.vo.article.FindRandomArticleReqVO;

import jakarta.servlet.http.HttpServletRequest;

/**
 * ClassName: ArticleService
 * Package: com.terminal.weblog.web.service
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-17 20:26
 * @Version 1.0
 */
public interface ArticleService {

    /**
     * 查询文章分页列表。
     *
     * @param findIndexArticlePageListReqVO 首页查询文章分页 VO
     * @return 响应参数工具类
     */
    Result findArticlePageList(FindIndexArticlePageListReqVO findIndexArticlePageListReqVO);

    /**
     * 从首页可见文章中抽取一篇，优先避开请求中列出的阅读记录。
     *
     * @param reqVO 随机漫步请求 VO，可省略
     * @return 抽中的文章 ID 和标题，无可用文章时数据为空
     */
    Result findRandomArticle(FindRandomArticleReqVO reqVO);

    /**
     * 获取文章详情。
     *
     * @param findArticleDetailReqVO 查询文章详情 VO
     * @param request HTTP请求
     * @return 响应参数工具类
     */
    Result findArticleDetail(FindArticleDetailReqVO findArticleDetailReqVO, HttpServletRequest request);
}
