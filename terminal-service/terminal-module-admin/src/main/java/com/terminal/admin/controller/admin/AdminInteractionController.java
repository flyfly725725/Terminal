package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.interaction.DeleteManageCommentReqVO;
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
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 管理员互动管理接口
 */
@RestController
@RequestMapping("/admin/interaction")
@Tag(name = "Admin 互动管理")
@SaCheckRole("ADMIN")
public class AdminInteractionController {

    @Resource
    private AdminInteractionService adminInteractionService;

    /**
     * 获取全部互动概览。
     *
     * @return 互动数据概览
     */
    @PostMapping("/overview")
    @Operation(summary = "获取全部互动概览")
    @ApiOperationLog(description = "获取全部互动概览")
    public Result<InteractionOverviewRspVO> findOverview() {
        return adminInteractionService.findAdminOverview();
    }

    /**
     * 获取全部评论列表。
     *
     * @param reqVO 评论管理分页请求
     * @return 评论管理分页响应
     */
    @PostMapping("/comment/list")
    @Operation(summary = "获取全部评论列表")
    @ApiOperationLog(description = "获取全部评论列表")
    public PageResult<FindCommentPageListRspVO> findCommentPageList(
            @RequestBody FindCommentPageListReqVO reqVO) {
        return adminInteractionService.findAdminCommentPageList(reqVO);
    }

    /**
     * 更新评论状态。
     *
     * @param reqVO 更新评论状态请求
     * @return 操作结果
     */
    @PostMapping("/comment/status/update")
    @Operation(summary = "更新评论状态")
    @ApiOperationLog(description = "更新评论状态")
    public Result<Void> updateCommentStatus(@RequestBody @Validated UpdateCommentStatusReqVO reqVO) {
        return adminInteractionService.updateAdminCommentStatus(reqVO);
    }

    /**
     * 删除评论。
     *
     * @param reqVO 管理端删除评论请求
     * @return 操作结果
     */
    @PostMapping("/comment/delete")
    @Operation(summary = "删除评论")
    @ApiOperationLog(description = "删除评论")
    public Result<Void> deleteComment(@RequestBody @Validated DeleteManageCommentReqVO reqVO) {
        return adminInteractionService.deleteAdminComment(reqVO);
    }

    /**
     * 获取全部点赞列表。
     *
     * @param reqVO 互动记录分页请求
     * @return 互动记录分页响应
     */
    @PostMapping("/like/list")
    @Operation(summary = "获取全部点赞列表")
    @ApiOperationLog(description = "获取全部点赞列表")
    public PageResult<FindInteractionPageListRspVO> findLikePageList(
            @RequestBody FindInteractionPageListReqVO reqVO) {
        return adminInteractionService.findAdminLikePageList(reqVO);
    }

    /**
     * 获取全部收藏列表。
     *
     * @param reqVO 互动记录分页请求
     * @return 互动记录分页响应
     */
    @PostMapping("/favorite/list")
    @Operation(summary = "获取全部收藏列表")
    @ApiOperationLog(description = "获取全部收藏列表")
    public PageResult<FindInteractionPageListRspVO> findFavoritePageList(
            @RequestBody FindInteractionPageListReqVO reqVO) {
        return adminInteractionService.findAdminFavoritePageList(reqVO);
    }
}
