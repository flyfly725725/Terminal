package com.terminal.web.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.interaction.ArticleInteractionStateRspVO;
import com.terminal.web.model.vo.interaction.FindMyInteractionPageListReqVO;
import com.terminal.web.model.vo.interaction.FindMyInteractionPageListRspVO;
import com.terminal.web.model.vo.interaction.UpdateArticleFavoriteReqVO;
import com.terminal.web.model.vo.interaction.UpdateArticleLikeReqVO;
import com.terminal.web.service.ArticleInteractionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 文章互动接口
 */
@RestController
@RequestMapping
@Api(tags = "文章互动")
public class ArticleInteractionController {

    @Resource
    private ArticleInteractionService articleInteractionService;

    @PostMapping("/article/like/update")
    @SaCheckLogin
    @RateLimiter(key = "article:like:update", time = 60, count = 60, failOpen = false)
    @ApiOperation(value = "更新文章点赞状态")
    @ApiOperationLog(description = "更新文章点赞状态")
    public Result<ArticleInteractionStateRspVO> updateLike(
            @RequestBody @Validated UpdateArticleLikeReqVO reqVO) {
        return articleInteractionService.updateLike(reqVO);
    }

    @PostMapping("/article/favorite/update")
    @SaCheckLogin
    @RateLimiter(key = "article:favorite:update", time = 60, count = 60, failOpen = false)
    @ApiOperation(value = "更新文章收藏状态")
    @ApiOperationLog(description = "更新文章收藏状态")
    public Result<ArticleInteractionStateRspVO> updateFavorite(
            @RequestBody @Validated UpdateArticleFavoriteReqVO reqVO) {
        return articleInteractionService.updateFavorite(reqVO);
    }

    @PostMapping("/user/interaction/like/list")
    @SaCheckLogin
    @ApiOperation(value = "获取我的点赞列表")
    @ApiOperationLog(description = "获取我的点赞列表")
    public PageResult<FindMyInteractionPageListRspVO> findMyLikePageList(
            @RequestBody FindMyInteractionPageListReqVO reqVO) {
        return articleInteractionService.findMyLikePageList(reqVO);
    }

    @PostMapping("/user/interaction/favorite/list")
    @SaCheckLogin
    @ApiOperation(value = "获取我的收藏列表")
    @ApiOperationLog(description = "获取我的收藏列表")
    public PageResult<FindMyInteractionPageListRspVO> findMyFavoritePageList(
            @RequestBody FindMyInteractionPageListReqVO reqVO) {
        return articleInteractionService.findMyFavoritePageList(reqVO);
    }

    @PostMapping("/user/interaction/comment/list")
    @SaCheckLogin
    @ApiOperation(value = "获取我的评论列表")
    @ApiOperationLog(description = "获取我的评论列表")
    public PageResult<FindMyInteractionPageListRspVO> findMyCommentPageList(
            @RequestBody FindMyInteractionPageListReqVO reqVO) {
        return articleInteractionService.findMyCommentPageList(reqVO);
    }
}
