package com.terminal.admin.controller.creator;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.article.*;
import com.terminal.admin.model.vo.tag.SearchTagReqVO;
import com.terminal.admin.service.AdminArticleService;
import com.terminal.admin.service.AdminCategoryService;
import com.terminal.admin.service.AdminTagService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 创作者文章模块
 */
@RestController
@RequestMapping("/creator/article")
@Tag(name = "创作者文章模块")
@SaCheckRole("CREATOR")
public class CreatorArticleController {

    @Resource
    private AdminArticleService adminArticleService;
    @Resource
    private AdminCategoryService adminCategoryService;
    @Resource
    private AdminTagService adminTagService;

    /**
     * 我的文章列表（只看自己的）。
     *
     * @param reqVO 查询文章分页数据入参 VO
     * @return 响应参数工具类
     */
    @PostMapping("/list")
    @Operation(summary = "我的文章列表")
    @ApiOperationLog(description = "我的文章列表")
    public Result findMyArticlePageList(@RequestBody @Validated FindArticlePageListReqVO reqVO) {
        return adminArticleService.findMyArticlePageList(reqVO);
    }

    /**
     * 文章详情。
     *
     * @param reqVO 查询文章详情请求参数
     * @return 响应参数工具类
     */
    @PostMapping("/detail")
    @Operation(summary = "文章详情")
    @ApiOperationLog(description = "文章详情")
    public Result findArticleDetail(@RequestBody @Validated FindArticleDetailReqVO reqVO) {
        return adminArticleService.findArticleDetail(reqVO);
    }

    /**
     * 发布文章。
     *
     * @param reqVO 发布文章 VO
     * @return 响应参数工具类
     */
    @PostMapping("/publish")
    @Operation(summary = "发布文章")
    @ApiOperationLog(description = "发布文章")
    @SaCheckRole("CREATOR")
    public Result publishArticle(@RequestBody @Validated PublishArticleReqVO reqVO) {
        return adminArticleService.publishArticle(reqVO);
    }

    /**
     * 修改文章。
     *
     * @param reqVO 更新文章请求参数
     * @return 响应参数工具类
     */
    @PostMapping("/update")
    @Operation(summary = "修改文章")
    @ApiOperationLog(description = "修改文章")
    @SaCheckRole("CREATOR")
    public Result updateArticle(@RequestBody @Validated UpdateArticleReqVO reqVO) {
        return adminArticleService.updateArticle(reqVO);
    }

    /**
     * 删除文章。
     *
     * @param reqVO 删除文章 VO
     * @return 响应参数工具类
     */
    @PostMapping("/delete")
    @Operation(summary = "删除文章")
    @ApiOperationLog(description = "删除文章")
    @SaCheckRole("CREATOR")
    public Result deleteArticle(@RequestBody @Validated DeleteArticleReqVO reqVO) {
        return adminArticleService.deleteArticle(reqVO);
    }

    /**
     * 获取所有分类。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/category/all")
    @Operation(summary = "分类 Select 下拉列表数据获取")
    @ApiOperationLog(description = "分类 Select 下拉列表数据获取")
    public Result allCategoryList() {
        return adminCategoryService.findCategorySelectList();
    }

    /**
     * 模糊查询标签列表。
     *
     * @return 响应参数工具类
     */
    @PostMapping("/tag/all")
    @Operation(summary = "模糊查询标签下拉列表数据获取")
    @ApiOperationLog(description = "模糊查询标签下拉列表数据获取")
    public Result allTagList() {
        return adminTagService.findTagSelectList();
    }

    /**
     * 模糊查询标签列表。
     *
     * @param searchTagReqVO 模糊查询标签下拉列表数据获取入参VO
     * @return 响应参数工具类
     */
    @PostMapping("/tag/search")
    @Operation(summary = "模糊查询标签下拉列表数据获取")
    @ApiOperationLog(description = "模糊查询标签下拉列表数据获取")
    public Result searchTag(@RequestBody SearchTagReqVO searchTagReqVO) {
        return adminTagService.SearchTag(searchTagReqVO);
    }
}
