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

    Result findArticlePageList(FindIndexArticlePageListReqVO findIndexArticlePageListReqVO);

    Result findArticleDetail(FindArticleDetailReqVO findArticleDetailReqVO, HttpServletRequest request);
}
