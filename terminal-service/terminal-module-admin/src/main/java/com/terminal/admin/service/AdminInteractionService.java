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

    PageResult<FindCommentPageListRspVO> findAdminCommentPageList(FindCommentPageListReqVO reqVO);

    PageResult<FindCommentPageListRspVO> findCreatorCommentPageList(FindCommentPageListReqVO reqVO);

    PageResult<FindInteractionPageListRspVO> findAdminLikePageList(FindInteractionPageListReqVO reqVO);

    PageResult<FindInteractionPageListRspVO> findCreatorLikePageList(FindInteractionPageListReqVO reqVO);

    PageResult<FindInteractionPageListRspVO> findAdminFavoritePageList(FindInteractionPageListReqVO reqVO);

    PageResult<FindInteractionPageListRspVO> findCreatorFavoritePageList(FindInteractionPageListReqVO reqVO);

    Result<InteractionOverviewRspVO> findAdminOverview();

    Result<InteractionOverviewRspVO> findCreatorOverview();

    Result<Void> updateAdminCommentStatus(UpdateCommentStatusReqVO reqVO);

    Result<Void> updateCreatorCommentStatus(UpdateCommentStatusReqVO reqVO);

    Result<Void> deleteAdminComment(DeleteManageCommentReqVO reqVO);
}
