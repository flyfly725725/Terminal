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

    Result findCategoryList();

    Result findCategoryArticlePageList(FindCategoryArticlePageListReqVO findCategoryArticlePageListReqVO);
}
