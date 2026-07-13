package com.terminal.admin.service;

import com.terminal.admin.model.vo.article.*;
import com.terminal.common.utils.Result;

/**
 * ClassName: AdminArticleService
 * Package: com.terminal.weblog.admin.service
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-13 21:18
 * @Version 1.0
 */
public interface AdminArticleService {


    Result publishArticle(PublishArticleReqVO publishArticleReqVO);

    Result deleteArticle(DeleteArticleReqVO deleteArticleReqVO);

    Result findArticlePageList(FindArticlePageListReqVO findArticlePageListReqVO);

    Result findArticleDetail(FindArticleDetailReqVO findArticleDetailReqVO);

    Result updateArticle(UpdateArticleReqVO updateArticleReqVO);

    Result updateArticleIsTop(UpdateArticleIsTopReqVO updateArticleIsTopReqVO);

    /**
     * 创作者文章列表（只查自己的）
     */
    Result findMyArticlePageList(FindArticlePageListReqVO findArticlePageListReqVO);
}
