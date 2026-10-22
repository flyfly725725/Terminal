package com.terminal.mp.service;

import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.category.MpCategoryArticleListReqVO;

/**
 * 小程序分类 Service 接口
 */
public interface MpCategoryService {

    /**
     * 获取分类列表。
     *
     * @return 分类列表
     */
    Result findCategoryList();

    /**
     * 获取分类下文章列表。
     *
     * @param reqVO 小程序分类文章列表请求 VO
     * @return 文章列表
     */
    Result findCategoryArticlePageList(MpCategoryArticleListReqVO reqVO);
}
