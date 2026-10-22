package com.terminal.web.service;

import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.interaction.ArticleInteractionStateRspVO;
import com.terminal.web.model.vo.interaction.UpdateArticleFavoriteReqVO;
import com.terminal.web.model.vo.interaction.UpdateArticleLikeReqVO;

/**
 * 前台文章互动服务
 */
public interface ArticleInteractionService {

    /**
     * 更新当前用户的点赞状态并返回文章最新点赞数。
     *
     * @param reqVO 更新文章点赞状态请求
     * @return 文章互动状态响应
     */
    Result<ArticleInteractionStateRspVO> updateLike(UpdateArticleLikeReqVO reqVO);

    /**
     * 更新当前用户的收藏状态并返回文章最新收藏数。
     *
     * @param reqVO 更新文章收藏状态请求
     * @return 文章互动状态响应
     */
    Result<ArticleInteractionStateRspVO> updateFavorite(UpdateArticleFavoriteReqVO reqVO);
}
