package com.terminal.web.service;

import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.category.FindCategoryArticlePageListReqVO;

/**
 * ClassName: CategoryService
 * Package: com.terminal.weblog.web.service
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-21 20:19
 * @Version 1.0
 */
public interface CategoryService {

    /**
     * 获取分类列表。
     *
     * @return 响应参数工具类
     */
    Result findCategoryList();

    /**
     * 查询分类文章分页数据。
     *
     * @param findCategoryArticlePageListReqVO 分类文章分页请求
     * @return 响应参数工具类
     */
    Result findCategoryArticlePageList(FindCategoryArticlePageListReqVO findCategoryArticlePageListReqVO);
}
