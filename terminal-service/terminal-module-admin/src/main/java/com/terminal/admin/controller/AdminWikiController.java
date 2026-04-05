package com.terminal.admin.controller;

import com.terminal.admin.model.vo.wiki.*;
import com.terminal.admin.service.AdminWikiService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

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
@Api(tags = "后台知识库模块")
@Slf4j
public class AdminWikiController {

    @Resource
    private AdminWikiService adminWikiService;

    /**
     * 新增知识�?
     *
     * @param addWikiReqVO 知识�?
     * @return R
     */
    @PostMapping("/add")
    @ApiOperation(value = "新增知识库")
    @ApiOperationLog(description = "新增知识库")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Result addWiki(@RequestBody @Validated AddWikiReqVO addWikiReqVO) {
        return adminWikiService.addWiki(addWikiReqVO);
    }

    /**
     * 删除知识�?
     *
     * @param deleteWikiReqVO
     * @return R
     */
    @PostMapping("/delete")
    @ApiOperation(value = "删除知识库")
    @ApiOperationLog(description = "删除知识库")
    public Result deleteWiki(@RequestBody @Validated DeleteWikiReqVO deleteWikiReqVO) {
        return adminWikiService.deleteWiki(deleteWikiReqVO);
    }

    /**
     * 查询知识库列�?
     *
     * @param findWikiPageListReqVO
     * @return R
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询知识库列表")
    @ApiOperationLog(description = "查询知识库列表")
    public PageResult findWikiPageList(@RequestBody @Validated FindWikiPageListReqVO findWikiPageListReqVO) {
        return adminWikiService.findWikiPageList(findWikiPageListReqVO);
    }

    /**
     * 更新知识库置顶状�?
     * @param updateWikiIsTopReqVO
     * @return R
     */
    @PostMapping("/isTop/update")
    @ApiOperation(value = "更新知识库置顶状态")
    @ApiOperationLog(description = "更新知识库置顶状态")
    public Result updateIsTop(@RequestBody @Validated UpdateWikiIsTopReqVO updateWikiIsTopReqVO){
        return adminWikiService.updateIsTop(updateWikiIsTopReqVO);
    }

    /**
     * 更新知识库发布状�?
     * @param updateWikiIsPublishReqVO
     * @return R
     */
    @PostMapping("/isPublish/update")
    @ApiOperation(value = "更新知识库发布状态")
    @ApiOperationLog(description = "更新知识库发布状态")
    public Result updateIsPublish(@RequestBody @Validated UpdateWikiIsPublishReqVO updateWikiIsPublishReqVO){
        return adminWikiService.updateIsPublish(updateWikiIsPublishReqVO);
    }

    /**
     *  更新知识�?
     * @param updateWikiReqVO
     * @return
     */
    @PostMapping("/update")
    @ApiOperation(value = "更新知识库")
    @ApiOperationLog(description = "更新知识库")
    public Result updateWiki(@RequestBody @Validated UpdateWikiReqVO updateWikiReqVO){
        return adminWikiService.updateWiki(updateWikiReqVO);
    }

    /**
     * 查询知识库目录列�?
     * @param findWikiCatalogListReqVO
     * @return R
     */
    @PostMapping("/catalog/list")
    @ApiOperation(value = "查询知识库目录列表")
    @ApiOperationLog(description = "查询知识库目录列表")
    public Result findWikiCatalogList(@RequestBody @Validated FindWikiCatalogListReqVO findWikiCatalogListReqVO){
        return adminWikiService.findWikiCatalogList(findWikiCatalogListReqVO);
    }

    /**
     * 更新知识库目�?
     * @param updateWikiCatalogReqVO
     * @return
     */
    @PostMapping("/catalog/update")
    @ApiOperation(value = "更新知识库目录")
    @ApiOperationLog(description = "更新知识库目录")
    public Result updateWikiCatalogs(@RequestBody @Validated UpdateWikiCatalogReqVO updateWikiCatalogReqVO){
        return adminWikiService.updateWikiCatalogs(updateWikiCatalogReqVO);
    }

}
