package com.terminal.admin.controller.creator;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.wiki.*;
import com.terminal.admin.service.AdminWikiService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.PageResult;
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
 * 创作者知识库模块
 */
@RestController
@RequestMapping("/creator/wiki")
@Tag(name = "创作者知识库模块")
@SaCheckRole("CREATOR")
public class CreatorWikiController {

    @Resource
    private AdminWikiService adminWikiService;

    /**
     * 我的知识库列表（只看自己的）。
     *
     * @param reqVO 查询知识库分页列表VO
     * @return 分页查询响应参数工具类
     */
    @PostMapping("/list")
    @Operation(summary = "我的知识库列表")
    @ApiOperationLog(description = "我的知识库列表")
    public PageResult findMyWikiPageList(@RequestBody @Validated FindWikiPageListReqVO reqVO) {
        return adminWikiService.findMyWikiPageList(reqVO);
    }

    /**
     * 新增知识库。
     *
     * @param reqVO 新增知识库VO
     * @return 响应参数工具类
     */
    @PostMapping("/add")
    @Operation(summary = "新增知识库")
    @ApiOperationLog(description = "新增知识库")
    @SaCheckRole("CREATOR")
    public Result addWiki(@RequestBody @Validated AddWikiReqVO reqVO) {
        return adminWikiService.addWiki(reqVO);
    }

    /**
     * 更新知识库。
     *
     * @param reqVO 更新知识库请求参数
     * @return 响应参数工具类
     */
    @PostMapping("/update")
    @Operation(summary = "更新知识库")
    @ApiOperationLog(description = "更新知识库")
    @SaCheckRole("CREATOR")
    public Result updateWiki(@RequestBody @Validated UpdateWikiReqVO reqVO) {
        return adminWikiService.updateWiki(reqVO);
    }

    /**
     * 删除知识库。
     *
     * @param reqVO 新增知识库VO
     * @return 响应参数工具类
     */
    @PostMapping("/delete")
    @Operation(summary = "删除知识库")
    @ApiOperationLog(description = "删除知识库")
    @SaCheckRole("CREATOR")
    public Result deleteWiki(@RequestBody @Validated DeleteWikiReqVO reqVO) {
        return adminWikiService.deleteWiki(reqVO);
    }

    /**
     * 更新知识库发布状态。
     *
     * @param reqVO 更新知识库发布状态 VO
     * @return 响应参数工具类
     */
    @PostMapping("/isPublish/update")
    @Operation(summary = "更新知识库发布状态")
    @ApiOperationLog(description = "更新知识库发布状态")
    @SaCheckRole("CREATOR")
    public Result updateIsPublish(@RequestBody @Validated UpdateWikiIsPublishReqVO reqVO) {
        return adminWikiService.updateIsPublish(reqVO);
    }

    /**
     * 查询知识库目录列表。
     *
     * @param reqVO 查询知识库目录列表请求参数
     * @return 响应参数工具类
     */
    @PostMapping("/catalog/list")
    @Operation(summary = "查询知识库目录列表")
    @ApiOperationLog(description = "查询知识库目录列表")
    public Result findWikiCatalogList(@RequestBody @Validated FindWikiCatalogListReqVO reqVO) {
        return adminWikiService.findWikiCatalogList(reqVO);
    }

    /**
     * 提供仅含当前用户文章的知识库整理候选列表。
     *
     * @param reqVO 创作者整理知识库时查询尚未选入目录的文章
     * @return 分页查询响应参数工具类
     */
    @PostMapping("/article/list")
    @Operation(summary = "查询知识库可选文章")
    @ApiOperationLog(description = "查询知识库可选文章")
    public PageResult findMyWikiArticlePageList(@RequestBody @Validated FindWikiArticlePageListReqVO reqVO) {
        return adminWikiService.findMyWikiArticlePageList(reqVO);
    }

    /**
     * 更新知识库目录。
     *
     * @param reqVO 更新知识库目录数据请求VO
     * @return 响应参数工具类
     */
    @PostMapping("/catalog/update")
    @Operation(summary = "更新知识库目录")
    @ApiOperationLog(description = "更新知识库目录")
    @SaCheckRole("CREATOR")
    public Result updateWikiCatalogs(@RequestBody @Validated UpdateWikiCatalogReqVO reqVO) {
        return adminWikiService.updateWikiCatalogs(reqVO);
    }
}
