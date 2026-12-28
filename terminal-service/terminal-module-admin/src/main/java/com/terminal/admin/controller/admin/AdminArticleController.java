package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.article.*;
import com.terminal.admin.service.AdminArticleService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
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
@Tag(name = "Admin 文章模块")
@SaCheckRole("ADMIN")
public class AdminArticleController {

    @Autowired
    private AdminArticleService adminArticleService;

    /**
     * 文章发布。
     *
     * @param publishArticleReqVO 发布文章 VO
     * @return 响应参数工具类
     */
    @PostMapping("/publish")
    @Operation(summary = "文章发布")
    @ApiOperationLog(description = "文章发布")
    public Result publishArticle(@RequestBody @Validated PublishArticleReqVO publishArticleReqVO) {
        return adminArticleService.publishArticle(publishArticleReqVO);
    }

    /**
     * 文章删除。
     *
     * @param deleteArticleReqVO 删除文章 VO
     * @return 响应参数工具类
     */
    @PostMapping("/delete")
    @Operation(summary = "文章删除")
    @ApiOperationLog(description = "文章删除")
    @SaCheckRole("ADMIN")
    public Result deleteArticle(@RequestBody @Validated DeleteArticleReqVO deleteArticleReqVO) {
        return adminArticleService.deleteArticle(deleteArticleReqVO);
    }

    /**
     * 文章列表。
     *
     * @param findArticlePageListReqVO 查询文章分页数据入参 VO
     * @return 响应参数工具类
     */
    @PostMapping("/list")
    @Operation(summary = "文章列表")
    @ApiOperationLog(description = "文章列表")
    public Result findArticlePageList(@RequestBody @Validated FindArticlePageListReqVO findArticlePageListReqVO) {
        return adminArticleService.findArticlePageList(findArticlePageListReqVO);
    }

    /**
     * 文章详情。
     *
     * @param findArticleDetailReqVO 查询文章详情请求参数
     * @return 响应参数工具类
     */
    @PostMapping("/detail")
    @Operation(summary = "文章详情")
    @ApiOperationLog(description = "文章详情")
    public Result findArticleDetail(@RequestBody @Validated FindArticleDetailReqVO findArticleDetailReqVO) {
        return adminArticleService.findArticleDetail(findArticleDetailReqVO);
    }

    /**
     * 文章更新。
     *
     * @param updateArticleReqVO 更新文章请求参数
     * @return 响应参数工具类
     */
    @PostMapping("/update")
    @Operation(summary = "文章更新")
    @ApiOperationLog(description = "文章更新")
    public Result updateArticle(@RequestBody @Validated UpdateArticleReqVO updateArticleReqVO) {
        return adminArticleService.updateArticle(updateArticleReqVO);
    }

    /**
     * 文章置顶。
     *
     * @param updateArticleIsTopReqVO 文章置顶VO
     * @return 响应参数工具类
     */
    @PostMapping("/isTop/update")
    @Operation(summary = "文章置顶")
    @ApiOperationLog(description = "文章置顶")
    public Result updateArticleIsTop(@RequestBody @Validated UpdateArticleIsTopReqVO updateArticleIsTopReqVO) {
        return adminArticleService.updateArticleIsTop(updateArticleIsTopReqVO);
    }

}
