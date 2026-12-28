package com.terminal.web.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.ArticleFavoriteDO;
import com.terminal.common.domain.entity.ArticleLikeDO;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.mapper.ArticleFavoriteMapper;
import com.terminal.common.domain.mapper.ArticleLikeMapper;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.SysUserMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.enums.article.ArticleStatusEnum;
import com.terminal.common.enums.auth.StateEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.service.MessageWriteService;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.interaction.ArticleInteractionStateRspVO;
import com.terminal.web.model.vo.interaction.UpdateArticleFavoriteReqVO;
import com.terminal.web.model.vo.interaction.UpdateArticleLikeReqVO;
import com.terminal.web.service.ArticleInteractionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 前台文章互动服务实现
 */
@Service
@Slf4j
public class ArticleInteractionServiceImpl implements ArticleInteractionService {

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private ArticleLikeMapper articleLikeMapper;

    @Resource
    private ArticleFavoriteMapper articleFavoriteMapper;

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private MessageWriteService messageWriteService;

    /**
     * 切换当前用户的点赞状态，仅在状态实际变化时更新计数和发送通知。
     *
     * @param reqVO 更新文章点赞状态请求
     * @return 文章互动状态响应
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<ArticleInteractionStateRspVO> updateLike(UpdateArticleLikeReqVO reqVO) {
        validateArticle(reqVO.getArticleId());
        String userUuid = getNormalUserUuid();
        LocalDateTime now = LocalDateTime.now();
        int changed;
        if (Boolean.TRUE.equals(reqVO.getIsLiked())) {
            ArticleLikeDO likeDO = ArticleLikeDO.builder()
                    .articleId(reqVO.getArticleId())
                    .userUuid(userUuid)
                    .createTime(now)
                    .updateTime(now)
                    .isDeleted(false)
                    .build();
            changed = articleLikeMapper.insertIfAbsent(likeDO)
                    + articleLikeMapper.activate(reqVO.getArticleId(), userUuid, now);
            if (changed > 0) {
                articleMapper.increaseLikeNum(reqVO.getArticleId());
            }
        } else {
            changed = articleLikeMapper.deactivate(reqVO.getArticleId(), userUuid, now);
            if (changed > 0) {
                articleMapper.decreaseLikeNum(reqVO.getArticleId());
            }
        }
        ArticleDO article = articleMapper.selectById(reqVO.getArticleId());
        if (Boolean.TRUE.equals(reqVO.getIsLiked()) && changed > 0) {
            ArticleLikeDO like = articleLikeMapper.selectOne(Wrappers.<ArticleLikeDO>lambdaQuery()
                    .eq(ArticleLikeDO::getArticleId, article.getId())
                    .eq(ArticleLikeDO::getUserUuid, userUuid));
            if (like == null) {
                log.error("点赞写入后未找到关联记录，articleId={}, userUuid={}", article.getId(), userUuid);
                throw new BizException(ResultCodeEnum.SYSTEM_ERROR);
            }
            messageWriteService.createArticleInteraction(article, userUuid, like.getId(), false);
        }
        return Result.success(ArticleInteractionStateRspVO.builder()
                .active(Boolean.TRUE.equals(reqVO.getIsLiked()))
                .count(defaultCount(article.getLikeNum()))
                .build());
    }

    /**
     * 切换当前用户的收藏状态，仅在状态实际变化时更新计数和发送通知。
     *
     * @param reqVO 更新文章收藏状态请求
     * @return 文章互动状态响应
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<ArticleInteractionStateRspVO> updateFavorite(UpdateArticleFavoriteReqVO reqVO) {
        validateArticle(reqVO.getArticleId());
        String userUuid = getNormalUserUuid();
        LocalDateTime now = LocalDateTime.now();
        int changed;
        if (Boolean.TRUE.equals(reqVO.getIsFavorited())) {
            ArticleFavoriteDO favoriteDO = ArticleFavoriteDO.builder()
                    .articleId(reqVO.getArticleId())
                    .userUuid(userUuid)
                    .createTime(now)
                    .updateTime(now)
                    .isDeleted(false)
                    .build();
            changed = articleFavoriteMapper.insertIfAbsent(favoriteDO)
                    + articleFavoriteMapper.activate(reqVO.getArticleId(), userUuid, now);
            if (changed > 0) {
                articleMapper.increaseFavoriteNum(reqVO.getArticleId());
            }
        } else {
            changed = articleFavoriteMapper.deactivate(reqVO.getArticleId(), userUuid, now);
            if (changed > 0) {
                articleMapper.decreaseFavoriteNum(reqVO.getArticleId());
            }
        }
        ArticleDO article = articleMapper.selectById(reqVO.getArticleId());
        if (Boolean.TRUE.equals(reqVO.getIsFavorited()) && changed > 0) {
            ArticleFavoriteDO favorite = articleFavoriteMapper.selectOne(Wrappers.<ArticleFavoriteDO>lambdaQuery()
                    .eq(ArticleFavoriteDO::getArticleId, article.getId())
                    .eq(ArticleFavoriteDO::getUserUuid, userUuid));
            if (favorite == null) {
                log.error("收藏写入后未找到关联记录，articleId={}, userUuid={}", article.getId(), userUuid);
                throw new BizException(ResultCodeEnum.SYSTEM_ERROR);
            }
            messageWriteService.createArticleInteraction(article, userUuid, favorite.getId(), true);
        }
        return Result.success(ArticleInteractionStateRspVO.builder()
                .active(Boolean.TRUE.equals(reqVO.getIsFavorited()))
                .count(defaultCount(article.getFavoriteNum()))
                .build());
    }

    /**
     * 校验文章是否存在、未删除且允许当前用户访问，草稿仅向管理员或创作者本人开放。
     *
     * @param articleId 文章ID
     */
    private void validateArticle(Long articleId) {
        ArticleDO article = articleMapper.selectById(articleId);
        if (article == null || Boolean.TRUE.equals(article.getIsDeleted())) {
            throw new BizException(ResultCodeEnum.ARTICLE_NOT_AVAILABLE);
        }
        boolean canAccessDraft = Objects.equals(article.getStatus(), ArticleStatusEnum.ARTICLE_STATUS_DRAFT.getCode())
                && StpUtil.isLogin()
                && (StpUtil.hasRole("ADMIN") || (StpUtil.hasRole("CREATOR")
                && Objects.equals(article.getAuthorId(), StpUtil.getLoginIdAsString())));
        if (!Objects.equals(article.getStatus(), ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode())
                && !canAccessDraft) {
            throw new BizException(ResultCodeEnum.ARTICLE_NOT_AVAILABLE);
        }
    }

    /**
     * 获取当前登录用户，并拒绝冻结或已删除的账号参与互动。
     *
     * @return 当前登录用户UUID
     */
    private String getNormalUserUuid() {
        String userUuid = StpUtil.getLoginIdAsString();
        SysUserDO user = sysUserMapper.selectById(userUuid);
        if (user == null || !Objects.equals(user.getState(), StateEnum.NORMAL.getCode())
                || Objects.equals(user.getIsDeleted(), 1)) {
            throw new BizException(ResultCodeEnum.USER_FREEZE);
        }
        return userUuid;
    }

    /**
     * 将未初始化的互动计数转换为零，供响应使用。
     *
     * @param count 互动计数
     * @return 非空互动计数
     */
    private Long defaultCount(Long count) {
        return count == null ? 0L : count;
    }
}
