package com.terminal.web.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.comment.AddCommentReqVO;
import com.terminal.web.model.vo.comment.DeleteCommentReqVO;
import com.terminal.web.model.vo.comment.CommentLocationReqVO;
import com.terminal.web.model.vo.comment.CommentLocationRspVO;
import com.terminal.web.model.vo.comment.FindCommentPageListReqVO;
import com.terminal.web.model.vo.comment.FindCommentPageListRspVO;
import com.terminal.web.model.vo.comment.FindCommentReplyPageListReqVO;
import com.terminal.web.service.CommentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 前台评论接口
 */
@RestController
@RequestMapping("/comment")
@Tag(name = "文章评论")
public class CommentController {

    @Resource
    private CommentService commentService;

    /**
     * 为站内评论通知定位目标评论所在的分页。
     *
     * @param reqVO 通知目标评论定位请求
     * @return 根评论和回复所在页
     */
    @PostMapping("/location")
    @Operation(summary = "定位评论")
    @ApiOperationLog(description = "定位评论")
    public Result<CommentLocationRspVO> findCommentLocation(@RequestBody @Validated CommentLocationReqVO reqVO) {
        return commentService.findCommentLocation(reqVO);
    }

    /**
     * 获取评论列表。
     *
     * @param reqVO 评论分页请求
     * @return 评论分页响应
     */
    @PostMapping("/list")
    @Operation(summary = "获取评论列表")
    @ApiOperationLog(description = "获取评论列表")
    public PageResult<FindCommentPageListRspVO> findCommentPageList(
            @RequestBody @Validated FindCommentPageListReqVO reqVO) {
        return commentService.findCommentPageList(reqVO);
    }

    /**
     * 获取评论回复列表。
     *
     * @param reqVO 评论回复分页请求
     * @return 评论分页响应
     */
    @PostMapping("/reply/list")
    @Operation(summary = "获取评论回复列表")
    @ApiOperationLog(description = "获取评论回复列表")
    public PageResult<FindCommentPageListRspVO> findCommentReplyPageList(
            @RequestBody @Validated FindCommentReplyPageListReqVO reqVO) {
        return commentService.findCommentReplyPageList(reqVO);
    }

    /**
     * 发表评论。
     *
     * @param reqVO 新增评论请求
     * @return 操作结果
     */
    @PostMapping("/add")
    @SaCheckLogin
    @RateLimiter(key = "comment:add", time = 60, count = 10, failOpen = false)
    @Operation(summary = "发表评论")
    @ApiOperationLog(description = "发表评论")
    public Result<Void> addComment(@RequestBody @Validated AddCommentReqVO reqVO) {
        return commentService.addComment(reqVO);
    }

    /**
     * 删除评论。
     *
     * @param reqVO 删除评论请求
     * @return 操作结果
     */
    @PostMapping("/delete")
    @SaCheckLogin
    @Operation(summary = "删除评论")
    @ApiOperationLog(description = "删除评论")
    public Result<Void> deleteComment(@RequestBody @Validated DeleteCommentReqVO reqVO) {
        return commentService.deleteComment(reqVO);
    }
}
