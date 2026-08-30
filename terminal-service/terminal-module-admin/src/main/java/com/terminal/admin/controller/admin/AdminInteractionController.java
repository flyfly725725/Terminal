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
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 管理员互动管理接口
 */
@RestController
@RequestMapping("/admin/interaction")
@Api(tags = "Admin 互动管理")
@SaCheckRole("ADMIN")
public class AdminInteractionController {

    @Resource
    private AdminInteractionService adminInteractionService;

    @PostMapping("/overview")
    @ApiOperation(value = "获取全部互动概览")
    @ApiOperationLog(description = "获取全部互动概览")
    public Result<InteractionOverviewRspVO> findOverview() {
        return adminInteractionService.findAdminOverview();
    }

    @PostMapping("/comment/list")
    @ApiOperation(value = "获取全部评论列表")
    @ApiOperationLog(description = "获取全部评论列表")
    public PageResult<FindCommentPageListRspVO> findCommentPageList(
            @RequestBody FindCommentPageListReqVO reqVO) {
        return adminInteractionService.findAdminCommentPageList(reqVO);
    }

    @PostMapping("/comment/status/update")
    @ApiOperation(value = "更新评论状态")
    @ApiOperationLog(description = "更新评论状态")
    public Result<Void> updateCommentStatus(@RequestBody @Validated UpdateCommentStatusReqVO reqVO) {
        return adminInteractionService.updateAdminCommentStatus(reqVO);
    }

    @PostMapping("/comment/delete")
    @ApiOperation(value = "删除评论")
    @ApiOperationLog(description = "删除评论")
    public Result<Void> deleteComment(@RequestBody @Validated DeleteManageCommentReqVO reqVO) {
        return adminInteractionService.deleteAdminComment(reqVO);
    }

    @PostMapping("/like/list")
    @ApiOperation(value = "获取全部点赞列表")
    @ApiOperationLog(description = "获取全部点赞列表")
    public PageResult<FindInteractionPageListRspVO> findLikePageList(
            @RequestBody FindInteractionPageListReqVO reqVO) {
        return adminInteractionService.findAdminLikePageList(reqVO);
    }

    @PostMapping("/favorite/list")
    @ApiOperation(value = "获取全部收藏列表")
    @ApiOperationLog(description = "获取全部收藏列表")
    public PageResult<FindInteractionPageListRspVO> findFavoritePageList(
            @RequestBody FindInteractionPageListReqVO reqVO) {
        return adminInteractionService.findAdminFavoritePageList(reqVO);
    }
}
