package com.terminal.web.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.interaction.ArticleInteractionStateRspVO;
import com.terminal.web.model.vo.interaction.UpdateArticleFavoriteReqVO;
import com.terminal.web.model.vo.interaction.UpdateArticleLikeReqVO;
import com.terminal.web.service.ArticleInteractionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 文章互动接口
 */
@RestController
@RequestMapping
@Tag(name = "文章互动")
public class ArticleInteractionController {

    @Resource
    private ArticleInteractionService articleInteractionService;

    /**
     * 更新文章点赞状态。
     *
     * @param reqVO 更新文章点赞状态请求
     * @return 文章互动状态响应
     */
    @PostMapping("/article/like/update")
    @SaCheckLogin
    @RateLimiter(key = "article:like:update", time = 60, count = 60, failOpen = false)
    @Operation(summary = "更新文章点赞状态")
    @ApiOperationLog(description = "更新文章点赞状态")
    public Result<ArticleInteractionStateRspVO> updateLike(
            @RequestBody @Validated UpdateArticleLikeReqVO reqVO) {
        return articleInteractionService.updateLike(reqVO);
    }

    /**
     * 更新文章收藏状态。
     *
     * @param reqVO 更新文章收藏状态请求
     * @return 文章互动状态响应
     */
    @PostMapping("/article/favorite/update")
    @SaCheckLogin
    @RateLimiter(key = "article:favorite:update", time = 60, count = 60, failOpen = false)
    @Operation(summary = "更新文章收藏状态")
    @ApiOperationLog(description = "更新文章收藏状态")
    public Result<ArticleInteractionStateRspVO> updateFavorite(
            @RequestBody @Validated UpdateArticleFavoriteReqVO reqVO) {
        return articleInteractionService.updateFavorite(reqVO);
    }
}
