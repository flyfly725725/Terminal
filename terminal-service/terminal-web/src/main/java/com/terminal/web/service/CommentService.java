package com.terminal.web.service;

import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.comment.AddCommentReqVO;
import com.terminal.web.model.vo.comment.DeleteCommentReqVO;
import com.terminal.web.model.vo.comment.FindCommentPageListReqVO;
import com.terminal.web.model.vo.comment.FindCommentPageListRspVO;
import com.terminal.web.model.vo.comment.FindCommentReplyPageListReqVO;

/**
 * 前台评论服务
 */
public interface CommentService {

    PageResult<FindCommentPageListRspVO> findCommentPageList(FindCommentPageListReqVO reqVO);

    PageResult<FindCommentPageListRspVO> findCommentReplyPageList(FindCommentReplyPageListReqVO reqVO);

    Result<Void> addComment(AddCommentReqVO reqVO);

    Result<Void> deleteComment(DeleteCommentReqVO reqVO);
}
