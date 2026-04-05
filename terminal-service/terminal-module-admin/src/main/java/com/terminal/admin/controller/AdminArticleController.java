package com.terminal.admin.controller;

import com.terminal.admin.model.vo.article.*;
import com.terminal.admin.service.AdminArticleService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 文章模块
 */
@RestController
@RequestMapping("/admin/article")
@Api(tags = "Admin 文章模块")
public class AdminArticleController {

    @Autowired
    private AdminArticleService adminArticleService;

    /**f
     * 文章发布
     *
     * @param publishArticleReqVO 文章发布VO
     * @return R
     */
    @PostMapping("/publish")
    @ApiOperation(value = "文章发布")
    @ApiOperationLog(description = "文章发布")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Result publishArticle(@RequestBody PublishArticleReqVO publishArticleReqVO) {
        return adminArticleService.publishArticle(publishArticleReqVO);
    }

    /**
     * 文章删除
     *
     * @param deleteArticleReqVO
     * @return
     */
    @PostMapping("/delete")
    @ApiOperation(value = "文章删除")
    @ApiOperationLog(description = "文章删除")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Result deleteArticle(@RequestBody @Validated DeleteArticleReqVO deleteArticleReqVO) {
        return adminArticleService.deleteArticle(deleteArticleReqVO);
    }

    /**
     * 文章列表
     *
     * @param findArticlePageListReqVO
     * @return R
     */
    @PostMapping("/list")
    @ApiOperation(value = "文章列表")
    @ApiOperationLog(description = "文章列表")
    public Result findArticlePageList(@RequestBody @Validated FindArticlePageListReqVO findArticlePageListReqVO) {
        return adminArticleService.findArticlePageList(findArticlePageListReqVO);
    }

    /**
     * 文章详情
     *
     * @param findArticleDetailReqVO
     * @return R
     */
    @PostMapping("/detail")
    @ApiOperation(value = "文章详情")
    @ApiOperationLog(description = "文章详情")
    public Result findArticleDetail(@RequestBody @Validated FindArticleDetailReqVO findArticleDetailReqVO) {
        return adminArticleService.findArticleDetail(findArticleDetailReqVO);
    }

    /**
     * 文章更新
     *
     * @param updateArticleReqVO
     * @return
     */
    @PostMapping("/update")
    @ApiOperation(value = "文章更新")
    @ApiOperationLog(description = "文章更新")
    public Result updateArticle(@RequestBody @Validated UpdateArticleReqVO updateArticleReqVO) {
        return adminArticleService.updateArticle(updateArticleReqVO);
    }

    /**
     * 文章置顶
     *
     * @param updateArticleIsTopReqVO
     * @return
     */
    @PostMapping("/isTop/update")
    @ApiOperation(value = "文章置顶")
    @ApiOperationLog(description = "文章置顶")
    public Result updateArticleIsTop(@RequestBody @Validated UpdateArticleIsTopReqVO updateArticleIsTopReqVO) {
        return adminArticleService.updateArticleIsTop(updateArticleIsTopReqVO);
    }

}
