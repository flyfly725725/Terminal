package com.terminal.admin.service;

import com.terminal.admin.model.vo.interaction.DeleteManageCommentReqVO;
import com.terminal.admin.model.vo.interaction.FindCommentPageListReqVO;
import com.terminal.admin.model.vo.interaction.FindCommentPageListRspVO;
import com.terminal.admin.model.vo.interaction.FindInteractionPageListReqVO;
import com.terminal.admin.model.vo.interaction.FindInteractionPageListRspVO;
import com.terminal.admin.model.vo.interaction.InteractionOverviewRspVO;
import com.terminal.admin.model.vo.interaction.UpdateCommentStatusReqVO;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;

/**
 * 管理端互动服务
 */
public interface AdminInteractionService {

    /**
     * 分页查询管理员可见的评论及审核信息。
     *
     * @param reqVO 评论管理分页请求
     * @return 评论管理分页响应
     */
    PageResult<FindCommentPageListRspVO> findAdminCommentPageList(FindCommentPageListReqVO reqVO);

    /**
     * 分页查询当前创作者文章下的评论。
     *
     * @param reqVO 评论管理分页请求
     * @return 评论管理分页响应
     */
    PageResult<FindCommentPageListRspVO> findCreatorCommentPageList(FindCommentPageListReqVO reqVO);

    /**
     * 分页查询管理员可见的有效点赞记录。
     *
     * @param reqVO 互动记录分页请求
     * @return 互动记录分页响应
     */
    PageResult<FindInteractionPageListRspVO> findAdminLikePageList(FindInteractionPageListReqVO reqVO);

    /**
     * 分页查询当前创作者文章下的有效点赞记录。
     *
     * @param reqVO 互动记录分页请求
     * @return 互动记录分页响应
     */
    PageResult<FindInteractionPageListRspVO> findCreatorLikePageList(FindInteractionPageListReqVO reqVO);

    /**
     * 分页查询管理员可见的有效收藏记录。
     *
     * @param reqVO 互动记录分页请求
     * @return 互动记录分页响应
     */
    PageResult<FindInteractionPageListRspVO> findAdminFavoritePageList(FindInteractionPageListReqVO reqVO);

    /**
     * 分页查询当前创作者文章下的有效收藏记录。
     *
     * @param reqVO 互动记录分页请求
     * @return 互动记录分页响应
     */
    PageResult<FindInteractionPageListRspVO> findCreatorFavoritePageList(FindInteractionPageListReqVO reqVO);

    /**
     * 汇总全站评论、点赞和收藏的总量及近七日新增量。
     *
     * @return 互动数据概览
     */
    Result<InteractionOverviewRspVO> findAdminOverview();

    /**
     * 汇总当前创作者文章的评论、点赞和收藏数据。
     *
     * @return 互动数据概览
     */
    Result<InteractionOverviewRspVO> findCreatorOverview();

    /**
     * 审核评论显示状态，并同步调整文章和楼层计数。
     *
     * @param reqVO 更新评论状态请求
     * @return 操作结果
     */
    Result<Void> updateAdminCommentStatus(UpdateCommentStatusReqVO reqVO);

    /**
     * 管理员软删除评论，并同步扣减可见评论计数。
     *
     * @param reqVO 管理端删除评论请求
     * @return 操作结果
     */
    Result<Void> deleteAdminComment(DeleteManageCommentReqVO reqVO);
}
