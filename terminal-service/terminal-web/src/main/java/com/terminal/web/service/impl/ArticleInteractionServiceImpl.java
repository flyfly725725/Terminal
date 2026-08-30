package com.terminal.web.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.ArticleCommentDO;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.ArticleFavoriteDO;
import com.terminal.common.domain.entity.ArticleLikeDO;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.mapper.ArticleCommentMapper;
import com.terminal.common.domain.mapper.ArticleFavoriteMapper;
import com.terminal.common.domain.mapper.ArticleLikeMapper;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.SysUserMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.enums.article.ArticleStatusEnum;
import com.terminal.common.enums.auth.StateEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.interaction.ArticleInteractionStateRspVO;
import com.terminal.web.model.vo.interaction.FindMyInteractionPageListReqVO;
import com.terminal.web.model.vo.interaction.FindMyInteractionPageListRspVO;
import com.terminal.web.model.vo.interaction.UpdateArticleFavoriteReqVO;
import com.terminal.web.model.vo.interaction.UpdateArticleLikeReqVO;
import com.terminal.web.service.ArticleInteractionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 前台文章互动服务实现
 */
@Service
public class ArticleInteractionServiceImpl implements ArticleInteractionService {

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private ArticleLikeMapper articleLikeMapper;

    @Resource
    private ArticleFavoriteMapper articleFavoriteMapper;

    @Resource
    private ArticleCommentMapper articleCommentMapper;

    @Resource
    private SysUserMapper sysUserMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<ArticleInteractionStateRspVO> updateLike(UpdateArticleLikeReqVO reqVO) {
        validateArticle(reqVO.getArticleId());
        String userUuid = getNormalUserUuid();
        LocalDateTime now = LocalDateTime.now();
        int changed;
        if (Boolean.TRUE.equals(reqVO.getIsLiked())) {
            changed = articleLikeMapper.insertIgnore(reqVO.getArticleId(), userUuid, now)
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
        return Result.success(ArticleInteractionStateRspVO.builder()
                .active(Boolean.TRUE.equals(reqVO.getIsLiked()))
                .count(defaultCount(article.getLikeNum()))
                .build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<ArticleInteractionStateRspVO> updateFavorite(UpdateArticleFavoriteReqVO reqVO) {
        validateArticle(reqVO.getArticleId());
        String userUuid = getNormalUserUuid();
        LocalDateTime now = LocalDateTime.now();
        int changed;
        if (Boolean.TRUE.equals(reqVO.getIsFavorited())) {
            changed = articleFavoriteMapper.insertIgnore(reqVO.getArticleId(), userUuid, now)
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
        return Result.success(ArticleInteractionStateRspVO.builder()
                .active(Boolean.TRUE.equals(reqVO.getIsFavorited()))
                .count(defaultCount(article.getFavoriteNum()))
                .build());
    }

    @Override
    public PageResult<FindMyInteractionPageListRspVO> findMyLikePageList(FindMyInteractionPageListReqVO reqVO) {
        String userUuid = StpUtil.getLoginIdAsString();
        Page<ArticleLikeDO> page = articleLikeMapper.selectPageList(
                reqVO.getCurrent(), reqVO.getSize(), null, Collections.singletonList(userUuid), null, null);
        Map<Long, ArticleDO> articleMap = findArticleMap(
                page.getRecords().stream().map(ArticleLikeDO::getArticleId).collect(Collectors.toList()));
        List<FindMyInteractionPageListRspVO> list = page.getRecords().stream()
                .map(item -> buildMyInteraction(
                        item.getId(), item.getArticleId(), item.getCreateTime(), null, articleMap))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return PageResult.success(page, list);
    }

    @Override
    public PageResult<FindMyInteractionPageListRspVO> findMyFavoritePageList(
            FindMyInteractionPageListReqVO reqVO) {
        String userUuid = StpUtil.getLoginIdAsString();
        Page<ArticleFavoriteDO> page = articleFavoriteMapper.selectPageList(
                reqVO.getCurrent(), reqVO.getSize(), null, Collections.singletonList(userUuid), null, null);
        Map<Long, ArticleDO> articleMap = findArticleMap(
                page.getRecords().stream().map(ArticleFavoriteDO::getArticleId).collect(Collectors.toList()));
        List<FindMyInteractionPageListRspVO> list = page.getRecords().stream()
                .map(item -> buildMyInteraction(
                        item.getId(), item.getArticleId(), item.getCreateTime(), null, articleMap))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return PageResult.success(page, list);
    }

    @Override
    public PageResult<FindMyInteractionPageListRspVO> findMyCommentPageList(
            FindMyInteractionPageListReqVO reqVO) {
        String userUuid = StpUtil.getLoginIdAsString();
        Page<ArticleCommentDO> page = articleCommentMapper.selectManagePage(
                reqVO.getCurrent(), reqVO.getSize(), null, Collections.singletonList(userUuid), null, null, null);
        Map<Long, ArticleDO> articleMap = findArticleMap(
                page.getRecords().stream().map(ArticleCommentDO::getArticleId).collect(Collectors.toList()));
        List<FindMyInteractionPageListRspVO> list = page.getRecords().stream()
                .map(item -> buildMyInteraction(item.getId(), item.getArticleId(), item.getCreateTime(),
                        Boolean.TRUE.equals(item.getIsDeleted()) ? null : item.getContent(), articleMap))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return PageResult.success(page, list);
    }

    private FindMyInteractionPageListRspVO buildMyInteraction(Long id, Long articleId, LocalDateTime createTime,
            String content, Map<Long, ArticleDO> articleMap) {
        ArticleDO article = articleMap.get(articleId);
        if (article == null) {
            return null;
        }
        return FindMyInteractionPageListRspVO.builder()
                .id(id)
                .articleId(articleId)
                .articleTitle(article.getTitle())
                .articleCover(article.getCover())
                .content(content)
                .createTime(createTime)
                .build();
    }

    private Map<Long, ArticleDO> findArticleMap(List<Long> articleIds) {
        List<Long> distinctIds = articleIds.stream().distinct().collect(Collectors.toList());
        if (distinctIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return articleMapper.selectBatchIds(distinctIds).stream()
                .collect(Collectors.toMap(ArticleDO::getId, Function.identity(), (left, right) -> left));
    }

    private void validateArticle(Long articleId) {
        ArticleDO article = articleMapper.selectById(articleId);
        if (article == null || Boolean.TRUE.equals(article.getIsDeleted())
                || !Objects.equals(article.getStatus(), ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode())) {
            throw new BizException(ResultCodeEnum.ARTICLE_NOT_AVAILABLE);
        }
    }

    private String getNormalUserUuid() {
        String userUuid = StpUtil.getLoginIdAsString();
        SysUserDO user = sysUserMapper.selectById(userUuid);
        if (user == null || !Objects.equals(user.getState(), StateEnum.NORMAL.getCode())
                || Objects.equals(user.getIsDeleted(), 1)) {
            throw new BizException(ResultCodeEnum.USER_FREEZE);
        }
        return userUuid;
    }

    private Long defaultCount(Long count) {
        return count == null ? 0L : count;
    }
}
