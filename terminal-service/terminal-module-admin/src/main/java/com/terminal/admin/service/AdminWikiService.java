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

    Result addWiki(AddWikiReqVO addWikiReqVO);

    Result deleteWiki(DeleteWikiReqVO deleteWikiReqVO);

    PageResult findWikiPageList(FindWikiPageListReqVO findWikiPageListReqVO);

    Result updateIsTop(UpdateWikiIsTopReqVO updateWikiIsTopReqVO);

    Result updateIsPublish(UpdateWikiIsPublishReqVO updateWikiIsPublishReqVO);

    Result updateWiki(UpdateWikiReqVO updateWikiReqVO);

    Result findWikiCatalogList(FindWikiCatalogListReqVO findWikiCatalogListReqVO);

    Result updateWikiCatalogs(UpdateWikiCatalogReqVO updateWikiCatalogReqVO);

    /**
     * 分页查询当前创作者可加入知识库的文章，排除编辑中已选文章。
     */
    PageResult findMyWikiArticlePageList(FindWikiArticlePageListReqVO reqVO);

    /**
     * 创作者知识库列表（只查自己的）
     */
    PageResult findMyWikiPageList(FindWikiPageListReqVO findWikiPageListReqVO);
}
