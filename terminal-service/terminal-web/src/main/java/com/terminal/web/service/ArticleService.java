package com.terminal.web.service;

import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.article.FindArticleDetailReqVO;
import com.terminal.web.model.vo.article.FindIndexArticlePageListReqVO;

import javax.servlet.http.HttpServletRequest;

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
     * 获取文章详情。
     *
     * @param findArticleDetailReqVO 查询文章详情 VO
     * @param request HTTP请求
     * @return 响应参数工具类
     */
    Result findArticleDetail(FindArticleDetailReqVO findArticleDetailReqVO, HttpServletRequest request);
}
