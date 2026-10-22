package com.terminal.admin.service;

import com.terminal.admin.model.vo.wiki.*;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;

/**
 * ClassName: AdminWikiService
 * Package: com.terminal.admin.service
 * Description:
 *
 * @Author: Smile
 * @Create: 25-12-16 11:12
 * @Version 1.0
 */
public interface AdminWikiService {

    /**
     * 新增知识库。
     *
     * @param addWikiReqVO 新增知识库VO
     * @return 响应参数工具类
     */
    Result addWiki(AddWikiReqVO addWikiReqVO);

    /**
     * 删除知识库。
     *
     * @param deleteWikiReqVO 新增知识库VO
     * @return 响应参数工具类
     */
    Result deleteWiki(DeleteWikiReqVO deleteWikiReqVO);

    /**
     * 知识库分页查询。
     *
     * @param findWikiPageListReqVO 查询知识库分页列表VO
     * @return 分页查询响应参数工具类
     */
    PageResult findWikiPageList(FindWikiPageListReqVO findWikiPageListReqVO);

    /**
     * 更新知识库置顶。
     *
     * @param updateWikiIsTopReqVO 更新知识库置顶请求参数
     * @return 响应参数工具类
     */
    Result updateIsTop(UpdateWikiIsTopReqVO updateWikiIsTopReqVO);

    /**
     * 更新知识库发布状态。
     *
     * @param updateWikiIsPublishReqVO 更新知识库发布状态 VO
     * @return 响应参数工具类
     */
    Result updateIsPublish(UpdateWikiIsPublishReqVO updateWikiIsPublishReqVO);

    /**
     * 更新知识库。
     *
     * @param updateWikiReqVO 更新知识库请求参数
     * @return 响应参数工具类
     */
    Result updateWiki(UpdateWikiReqVO updateWikiReqVO);

    /**
     * 查询知识库目录列表。
     *
     * @param findWikiCatalogListReqVO 查询知识库目录列表请求参数
     * @return 响应参数工具类
     */
    Result findWikiCatalogList(FindWikiCatalogListReqVO findWikiCatalogListReqVO);

    /**
     * 更新知识库目录。
     *
     * @param updateWikiCatalogReqVO 更新知识库目录数据请求VO
     * @return 响应参数工具类
     */
    Result updateWikiCatalogs(UpdateWikiCatalogReqVO updateWikiCatalogReqVO);

    /**
     * 分页查询当前创作者可加入知识库的文章，排除编辑中已选文章。
     *
     * @param reqVO 创作者整理知识库时查询尚未选入目录的文章
     * @return 分页查询响应参数工具类
     */
    PageResult findMyWikiArticlePageList(FindWikiArticlePageListReqVO reqVO);

    /**
     * 创作者知识库列表（只查自己的）。
     *
     * @param findWikiPageListReqVO 查询知识库分页列表VO
     * @return 分页查询响应参数工具类
     */
    PageResult findMyWikiPageList(FindWikiPageListReqVO findWikiPageListReqVO);
}
