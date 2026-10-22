package com.terminal.web.service;

import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.comment.AddCommentReqVO;
import com.terminal.web.model.vo.comment.DeleteCommentReqVO;
import com.terminal.web.model.vo.comment.CommentLocationReqVO;
import com.terminal.web.model.vo.comment.CommentLocationRspVO;
import com.terminal.web.model.vo.comment.FindCommentPageListReqVO;
import com.terminal.web.model.vo.comment.FindCommentPageListRspVO;
import com.terminal.web.model.vo.comment.FindCommentReplyPageListReqVO;

/**
 * 前台评论服务
 */
public interface CommentService {

    /**
     * 计算通知目标评论在公开列表中的位置。
     *
     * @param reqVO 通知目标评论定位请求
     * @return 根评论和回复所在页
     */
    Result<CommentLocationRspVO> findCommentLocation(CommentLocationReqVO reqVO);

    /**
     * 分页查询文章可展示的顶级评论。
     *
     * @param reqVO 评论分页请求
     * @return 评论分页响应
     */
    PageResult<FindCommentPageListRspVO> findCommentPageList(FindCommentPageListReqVO reqVO);

    /**
     * 分页查询指定顶级评论下可展示的回复。
     *
     * @param reqVO 评论回复分页请求
     * @return 评论分页响应
     */
    PageResult<FindCommentPageListRspVO> findCommentReplyPageList(FindCommentReplyPageListReqVO reqVO);

    /**
     * 发布文章评论或回复，并更新可见评论数量。
     *
     * @param reqVO 新增评论请求
     * @return 操作结果
     */
    Result<Void> addComment(AddCommentReqVO reqVO);

    /**
     * 由评论作者删除自己的评论，并同步调整相关计数。
     *
     * @param reqVO 删除评论请求
     * @return 操作结果
     */
    Result<Void> deleteComment(DeleteCommentReqVO reqVO);
}
