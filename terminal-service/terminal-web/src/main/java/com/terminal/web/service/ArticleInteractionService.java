package com.terminal.web.service;

import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.interaction.ArticleInteractionStateRspVO;
import com.terminal.web.model.vo.interaction.FindMyInteractionPageListReqVO;
import com.terminal.web.model.vo.interaction.FindMyInteractionPageListRspVO;
import com.terminal.web.model.vo.interaction.UpdateArticleFavoriteReqVO;
import com.terminal.web.model.vo.interaction.UpdateArticleLikeReqVO;

/**
 * 前台文章互动服务
 */
public interface ArticleInteractionService {

    Result<ArticleInteractionStateRspVO> updateLike(UpdateArticleLikeReqVO reqVO);

    Result<ArticleInteractionStateRspVO> updateFavorite(UpdateArticleFavoriteReqVO reqVO);

    PageResult<FindMyInteractionPageListRspVO> findMyLikePageList(FindMyInteractionPageListReqVO reqVO);

    PageResult<FindMyInteractionPageListRspVO> findMyFavoritePageList(FindMyInteractionPageListReqVO reqVO);

    PageResult<FindMyInteractionPageListRspVO> findMyCommentPageList(FindMyInteractionPageListReqVO reqVO);
}
