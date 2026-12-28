package com.terminal.web.controller;

import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.category.FindCategoryArticlePageListReqVO;
import com.terminal.web.service.CategoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: CategoryController
 * Package: com.terminal.weblog.web.controller
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-21 20:18
 * @Version 1.0
 */

@RestController
@RequestMapping("/category")
@Tag(name = "分类")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 前台获取分类列表。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/list")
    @Operation(summary = "前台获取分类列表")
    @ApiOperationLog(description = "前台获取分类列表")
    @RateLimiter(key = "category:list", time = 60, count = 120)
    public Result findCategoryList() {
        return categoryService.findCategoryList();
    }

    /**
     * 前台获取分类下文章分页列表。
     *
     * @param findCategoryArticlePageListReqVO 分类文章分页请求
     * @return 响应参数工具类
     */
    @PostMapping("/article/list")
    @Operation(summary = "前台获取分类下文章分页列表")
    @ApiOperationLog(description = "前台获取分类下文章分页列表")
    @RateLimiter(key = "category:article:list", time = 60, count = 60)
    public Result findCategoryArticlePageList(
            @RequestBody @Validated FindCategoryArticlePageListReqVO findCategoryArticlePageListReqVO) {
        return categoryService.findCategoryArticlePageList(findCategoryArticlePageListReqVO);
    }

}
