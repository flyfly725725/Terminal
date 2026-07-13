package com.terminal.admin.controller.creator;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.article.*;
import com.terminal.admin.service.AdminArticleService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 创作者文章模块
 */
@RestController
@RequestMapping("/creator/article")
@Api(tags = "创作者文章模块")
@SaCheckRole("originator")
public class CreatorArticleController {

    @Resource
    private AdminArticleService adminArticleService;

    /**
     * 我的文章列表（只看自己的）
     */
    @PostMapping("/list")
    @ApiOperation(value = "我的文章列表")
    @ApiOperationLog(description = "我的文章列表")
    public Result findMyArticlePageList(@RequestBody @Validated FindArticlePageListReqVO reqVO) {
        return adminArticleService.findMyArticlePageList(reqVO);
    }

    /**
     * 文章详情
     */
    @PostMapping("/detail")
    @ApiOperation(value = "文章详情")
    @ApiOperationLog(description = "文章详情")
    public Result findArticleDetail(@RequestBody @Validated FindArticleDetailReqVO reqVO) {
        return adminArticleService.findArticleDetail(reqVO);
    }

    /**
     * 发布文章
     */
    @PostMapping("/publish")
    @ApiOperation(value = "发布文章")
    @ApiOperationLog(description = "发布文章")
    public Result publishArticle(@RequestBody @Validated PublishArticleReqVO reqVO) {
        return adminArticleService.publishArticle(reqVO);
    }

    /**
     * 修改文章
     */
    @PostMapping("/update")
    @ApiOperation(value = "修改文章")
    @ApiOperationLog(description = "修改文章")
    public Result updateArticle(@RequestBody @Validated UpdateArticleReqVO reqVO) {
        return adminArticleService.updateArticle(reqVO);
    }

    /**
     * 删除文章
     */
    @PostMapping("/delete")
    @ApiOperation(value = "删除文章")
    @ApiOperationLog(description = "删除文章")
    public Result deleteArticle(@RequestBody @Validated DeleteArticleReqVO reqVO) {
        return adminArticleService.deleteArticle(reqVO);
    }
}
