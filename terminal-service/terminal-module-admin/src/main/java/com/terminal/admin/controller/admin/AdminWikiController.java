package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.wiki.*;
import com.terminal.admin.service.AdminWikiService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * ClassName: AdminWikiController
 * Package: com.terminal.admin.controller
 * Description:
 *
 * @Author: Smile
 * @Create: 25-12-16 10:56
 * @Version 1.0
 */

@RestController
@RequestMapping("/admin/wiki")
@Tag(name = "后台知识库模块")
@Slf4j
@SaCheckRole("ADMIN")
public class AdminWikiController {

    @Resource
    private AdminWikiService adminWikiService;

    /**
     * 新增知识库。
     *
     * @param addWikiReqVO 新增知识库VO
     * @return 响应参数工具类
     */
    @PostMapping("/add")
    @Operation(summary = "新增知识库")
    @ApiOperationLog(description = "新增知识库")
    @SaCheckRole("ADMIN")
    public Result addWiki(@RequestBody @Validated AddWikiReqVO addWikiReqVO) {
        return adminWikiService.addWiki(addWikiReqVO);
    }

    /**
     * 删除知识库。
     *
     * @param deleteWikiReqVO 新增知识库VO
     * @return 响应参数工具类
     */
    @PostMapping("/delete")
    @Operation(summary = "删除知识库")
    @ApiOperationLog(description = "删除知识库")
    public Result deleteWiki(@RequestBody @Validated DeleteWikiReqVO deleteWikiReqVO) {
        return adminWikiService.deleteWiki(deleteWikiReqVO);
    }

    /**
     * 查询知识库列表。
     *
     * @param findWikiPageListReqVO 查询知识库分页列表VO
     * @return 分页查询响应参数工具类
     */
    @PostMapping("/list")
    @Operation(summary = "查询知识库列表")
    @ApiOperationLog(description = "查询知识库列表")
    public PageResult findWikiPageList(@RequestBody @Validated FindWikiPageListReqVO findWikiPageListReqVO) {
        return adminWikiService.findWikiPageList(findWikiPageListReqVO);
    }

    /**
     * 更新知识库置顶状态。
     *
     * @param updateWikiIsTopReqVO 更新知识库置顶请求参数
     * @return 响应参数工具类
     */
    @PostMapping("/isTop/update")
    @Operation(summary = "更新知识库置顶状态")
    @ApiOperationLog(description = "更新知识库置顶状态")
    public Result updateIsTop(@RequestBody @Validated UpdateWikiIsTopReqVO updateWikiIsTopReqVO) {
        return adminWikiService.updateIsTop(updateWikiIsTopReqVO);
    }

    /**
     * 更新知识库发布状态。
     *
     * @param updateWikiIsPublishReqVO 更新知识库发布状态 VO
     * @return 响应参数工具类
     */
    @PostMapping("/isPublish/update")
    @Operation(summary = "更新知识库发布状态")
    @ApiOperationLog(description = "更新知识库发布状态")
    public Result updateIsPublish(@RequestBody @Validated UpdateWikiIsPublishReqVO updateWikiIsPublishReqVO) {
        return adminWikiService.updateIsPublish(updateWikiIsPublishReqVO);
    }

    /**
     * 更新知识库。
     *
     * @param updateWikiReqVO 更新知识库请求参数
     * @return 响应参数工具类
     */
    @PostMapping("/update")
    @Operation(summary = "更新知识库")
    @ApiOperationLog(description = "更新知识库")
    public Result updateWiki(@RequestBody @Validated UpdateWikiReqVO updateWikiReqVO) {
        return adminWikiService.updateWiki(updateWikiReqVO);
    }

    /**
     * 查询知识库目录列表。
     *
     * @param findWikiCatalogListReqVO 查询知识库目录列表请求参数
     * @return 响应参数工具类
     */
    @PostMapping("/catalog/list")
    @Operation(summary = "查询知识库目录列表")
    @ApiOperationLog(description = "查询知识库目录列表")
    public Result findWikiCatalogList(@RequestBody @Validated FindWikiCatalogListReqVO findWikiCatalogListReqVO) {
        return adminWikiService.findWikiCatalogList(findWikiCatalogListReqVO);
    }

    /**
     * 更新知识库目录。
     *
     * @param updateWikiCatalogReqVO 更新知识库目录数据请求VO
     * @return 响应参数工具类
     */
    @PostMapping("/catalog/update")
    @Operation(summary = "更新知识库目录")
    @ApiOperationLog(description = "更新知识库目录")
    public Result updateWikiCatalogs(@RequestBody @Validated UpdateWikiCatalogReqVO updateWikiCatalogReqVO) {
        return adminWikiService.updateWikiCatalogs(updateWikiCatalogReqVO);
    }

}