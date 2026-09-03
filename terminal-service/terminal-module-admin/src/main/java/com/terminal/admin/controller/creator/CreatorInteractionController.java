package com.terminal.admin.controller.creator;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.terminal.admin.model.vo.interaction.FindCommentPageListReqVO;
import com.terminal.admin.model.vo.interaction.FindCommentPageListRspVO;
import com.terminal.admin.model.vo.interaction.FindInteractionPageListReqVO;
import com.terminal.admin.model.vo.interaction.FindInteractionPageListRspVO;
import com.terminal.admin.model.vo.interaction.InteractionOverviewRspVO;
import com.terminal.admin.model.vo.interaction.UpdateCommentStatusReqVO;
import com.terminal.admin.service.AdminInteractionService;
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
 * 创作者互动管理接口
 */
@RestController
@RequestMapping("/creator/interaction")
@Api(tags = "创作者互动管理")
@SaCheckRole(value = {"CREATOR", "READER"}, mode = SaMode.OR)
public class CreatorInteractionController {

    @Resource
    private AdminInteractionService adminInteractionService;

    @PostMapping("/overview")
    @ApiOperation(value = "获取我的互动概览")
    @ApiOperationLog(description = "获取我的互动概览")
    public Result<InteractionOverviewRspVO> findOverview() {
        return adminInteractionService.findCreatorOverview();
    }

    @PostMapping("/comment/list")
    @ApiOperation(value = "获取我的文章评论列表")
    @ApiOperationLog(description = "获取我的文章评论列表")
    public PageResult<FindCommentPageListRspVO> findCommentPageList(
            @RequestBody FindCommentPageListReqVO reqVO) {
        return adminInteractionService.findCreatorCommentPageList(reqVO);
    }

    @PostMapping("/comment/status/update")
    @ApiOperation(value = "更新我的文章评论状态")
    @ApiOperationLog(description = "更新我的文章评论状态")
    public Result<Void> updateCommentStatus(@RequestBody @Validated UpdateCommentStatusReqVO reqVO) {
        return adminInteractionService.updateCreatorCommentStatus(reqVO);
    }

    @PostMapping("/like/list")
    @ApiOperation(value = "获取我的文章点赞列表")
    @ApiOperationLog(description = "获取我的文章点赞列表")
    public PageResult<FindInteractionPageListRspVO> findLikePageList(
            @RequestBody FindInteractionPageListReqVO reqVO) {
        return adminInteractionService.findCreatorLikePageList(reqVO);
    }

    @PostMapping("/favorite/list")
    @ApiOperation(value = "获取我的文章收藏列表")
    @ApiOperationLog(description = "获取我的文章收藏列表")
    public PageResult<FindInteractionPageListRspVO> findFavoritePageList(
            @RequestBody FindInteractionPageListReqVO reqVO) {
        return adminInteractionService.findCreatorFavoritePageList(reqVO);
    }
}
