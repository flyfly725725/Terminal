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
     */
    Result<CommentLocationRspVO> findCommentLocation(CommentLocationReqVO reqVO);

    PageResult<FindCommentPageListRspVO> findCommentPageList(FindCommentPageListReqVO reqVO);

    PageResult<FindCommentPageListRspVO> findCommentReplyPageList(FindCommentReplyPageListReqVO reqVO);

    Result<Void> addComment(AddCommentReqVO reqVO);

    Result<Void> deleteComment(DeleteCommentReqVO reqVO);
}
