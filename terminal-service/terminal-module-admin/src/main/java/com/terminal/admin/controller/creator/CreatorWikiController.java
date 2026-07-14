package com.terminal.admin.controller.creator;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.wiki.*;
import com.terminal.admin.service.AdminWikiService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.PageResult;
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
 * 创作者知识库模块
 */
@RestController
@RequestMapping("/creator/wiki")
@Api(tags = "创作者知识库模块")
@SaCheckRole("originator")
public class CreatorWikiController {

    @Resource
    private AdminWikiService adminWikiService;

    /**
     * 我的知识库列表（只看自己的）
     */
    @PostMapping("/list")
    @ApiOperation(value = "我的知识库列表")
    @ApiOperationLog(description = "我的知识库列表")
    public PageResult findMyWikiPageList(@RequestBody @Validated FindWikiPageListReqVO reqVO) {
        return adminWikiService.findMyWikiPageList(reqVO);
    }

    /**
     * 新增知识库
     */
    @PostMapping("/add")
    @ApiOperation(value = "新增知识库")
    @ApiOperationLog(description = "新增知识库")
    @SaCheckRole("originator")
    public Result addWiki(@RequestBody @Validated AddWikiReqVO reqVO) {
        return adminWikiService.addWiki(reqVO);
    }

    /**
     * 更新知识库
     */
    @PostMapping("/update")
    @ApiOperation(value = "更新知识库")
    @ApiOperationLog(description = "更新知识库")
    @SaCheckRole("originator")
    public Result updateWiki(@RequestBody @Validated UpdateWikiReqVO reqVO) {
        return adminWikiService.updateWiki(reqVO);
    }

    /**
     * 删除知识库
     */
    @PostMapping("/delete")
    @ApiOperation(value = "删除知识库")
    @ApiOperationLog(description = "删除知识库")
    @SaCheckRole("originator")
    public Result deleteWiki(@RequestBody @Validated DeleteWikiReqVO reqVO) {
        return adminWikiService.deleteWiki(reqVO);
    }

    /**
     * 更新知识库发布状态
     */
    @PostMapping("/isPublish/update")
    @ApiOperation(value = "更新知识库发布状态")
    @ApiOperationLog(description = "更新知识库发布状态")
    @SaCheckRole("originator")
    public Result updateIsPublish(@RequestBody @Validated UpdateWikiIsPublishReqVO reqVO) {
        return adminWikiService.updateIsPublish(reqVO);
    }

    /**
     * 查询知识库目录列表
     */
    @PostMapping("/catalog/list")
    @ApiOperation(value = "查询知识库目录列表")
    @ApiOperationLog(description = "查询知识库目录列表")
    public Result findWikiCatalogList(@RequestBody @Validated FindWikiCatalogListReqVO reqVO) {
        return adminWikiService.findWikiCatalogList(reqVO);
    }

    /**
     * 更新知识库目录
     */
    @PostMapping("/catalog/update")
    @ApiOperation(value = "更新知识库目录")
    @ApiOperationLog(description = "更新知识库目录")
    @SaCheckRole("originator")
    public Result updateWikiCatalogs(@RequestBody @Validated UpdateWikiCatalogReqVO reqVO) {
        return adminWikiService.updateWikiCatalogs(reqVO);
    }
}
