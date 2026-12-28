package com.terminal.mp.controller;

import com.terminal.common.utils.Result;
import com.terminal.mp.model.vo.category.MpCategoryArticleListReqVO;
import com.terminal.mp.service.MpCategoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 小程序分类 Controller
 */
@RestController
@RequestMapping("/mp")
@Tag(name = "小程序-分类接口")
public class MpCategoryController {

    @Resource
    private MpCategoryService mpCategoryService;

    /**
     * 分类列表。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/category/list")
    @Operation(summary = "分类列表")
    public Result findCategoryList() {
        return mpCategoryService.findCategoryList();
    }

    /**
     * 分类下文章列表。
     *
     * @param reqVO 小程序分类文章列表请求 VO
     * @return 响应参数工具类
     */
    @PostMapping("/category/article/list")
    @Operation(summary = "分类文章列表")
    public Result findCategoryArticlePageList(@RequestBody @Validated MpCategoryArticleListReqVO reqVO) {
        return mpCategoryService.findCategoryArticlePageList(reqVO);
    }
}
