package com.terminal.admin.controller.creator;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.terminal.admin.model.vo.interaction.FindCommentPageListReqVO;
import com.terminal.admin.model.vo.interaction.FindCommentPageListRspVO;
import com.terminal.admin.model.vo.interaction.FindInteractionPageListReqVO;
import com.terminal.admin.model.vo.interaction.FindInteractionPageListRspVO;
import com.terminal.admin.model.vo.interaction.InteractionOverviewRspVO;
import com.terminal.admin.service.AdminInteractionService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 创作者互动管理接口
 */
@RestController
@RequestMapping("/creator/interaction")
@Tag(name = "创作者互动管理")
@SaCheckRole(value = {"CREATOR", "READER"}, mode = SaMode.OR)
public class CreatorInteractionController {

    @Resource
    private AdminInteractionService adminInteractionService;

    /**
     * 获取我的互动概览。
     *
     * @return 互动数据概览
     */
    @PostMapping("/overview")
    @Operation(summary = "获取我的互动概览")
    @ApiOperationLog(description = "获取我的互动概览")
    public Result<InteractionOverviewRspVO> findOverview() {
        return adminInteractionService.findCreatorOverview();
    }

    /**
     * 获取我的文章评论列表。
     *
     * @param reqVO 评论管理分页请求
     * @return 评论管理分页响应
     */
    @PostMapping("/comment/list")
    @Operation(summary = "获取我的文章评论列表")
    @ApiOperationLog(description = "获取我的文章评论列表")
    public PageResult<FindCommentPageListRspVO> findCommentPageList(
            @RequestBody FindCommentPageListReqVO reqVO) {
        return adminInteractionService.findCreatorCommentPageList(reqVO);
    }

    /**
     * 获取我的文章点赞列表。
     *
     * @param reqVO 互动记录分页请求
     * @return 互动记录分页响应
     */
    @PostMapping("/like/list")
    @Operation(summary = "获取我的文章点赞列表")
    @ApiOperationLog(description = "获取我的文章点赞列表")
    public PageResult<FindInteractionPageListRspVO> findLikePageList(
            @RequestBody FindInteractionPageListReqVO reqVO) {
        return adminInteractionService.findCreatorLikePageList(reqVO);
    }

    /**
     * 获取我的文章收藏列表。
     *
     * @param reqVO 互动记录分页请求
     * @return 互动记录分页响应
     */
    @PostMapping("/favorite/list")
    @Operation(summary = "获取我的文章收藏列表")
    @ApiOperationLog(description = "获取我的文章收藏列表")
    public PageResult<FindInteractionPageListRspVO> findFavoritePageList(
            @RequestBody FindInteractionPageListReqVO reqVO) {
        return adminInteractionService.findCreatorFavoritePageList(reqVO);
    }
}
