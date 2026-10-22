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


    /**
     * 文章发布。
     *
     * @param publishArticleReqVO 发布文章 VO
     * @return 响应参数工具类
     */
    Result publishArticle(PublishArticleReqVO publishArticleReqVO);

    /**
     * 删除文章。
     *
     * @param deleteArticleReqVO 删除文章 VO
     * @return 响应参数工具类
     */
    Result deleteArticle(DeleteArticleReqVO deleteArticleReqVO);

    /**
     * 查询文章列表。
     *
     * @param findArticlePageListReqVO 查询文章分页数据入参 VO
     * @return 响应参数工具类
     */
    Result findArticlePageList(FindArticlePageListReqVO findArticlePageListReqVO);

    /**
     * 查询文章详情。
     *
     * @param findArticleDetailReqVO 查询文章详情请求参数
     * @return 响应参数工具类
     */
    Result findArticleDetail(FindArticleDetailReqVO findArticleDetailReqVO);

    /**
     * 修改文章。
     *
     * @param updateArticleReqVO 更新文章请求参数
     * @return 响应参数工具类
     */
    Result updateArticle(UpdateArticleReqVO updateArticleReqVO);

    /**
     * 修改文章置顶。
     *
     * @param updateArticleIsTopReqVO 文章置顶VO
     * @return 响应参数工具类
     */
    Result updateArticleIsTop(UpdateArticleIsTopReqVO updateArticleIsTopReqVO);

    /**
     * 创作者文章列表（只查自己的）。
     *
     * @param findArticlePageListReqVO 查询文章分页数据入参 VO
     * @return 响应参数工具类
     */
    Result findMyArticlePageList(FindArticlePageListReqVO findArticlePageListReqVO);
}
