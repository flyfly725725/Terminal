package com.terminal.web.controller;

import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.category.FindCategoryArticlePageListReqVO;
import com.terminal.web.service.CategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
@Api(tags = "分类")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @PostMapping("/list")
    @ApiOperation(value = "前台获取分类列表")
    @ApiOperationLog(description = "前台获取分类列表")
    @RateLimiter(key = "category:list", time = 60, count = 120)
    public Result findCategoryList() {
        return categoryService.findCategoryList();
    }

    @PostMapping("/article/list")
    @ApiOperation(value = "前台获取分类下文章分页列表")
    @ApiOperationLog(description = "前台获取分类下文章分页列表")
    @RateLimiter(key = "category:article:list", time = 60, count = 60)
    public Result findCategoryArticlePageList(
            @RequestBody @Validated FindCategoryArticlePageListReqVO findCategoryArticlePageListReqVO) {
        return categoryService.findCategoryArticlePageList(findCategoryArticlePageListReqVO);
    }

}
