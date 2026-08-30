package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.ArticleFavoriteDO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 文章收藏 Mapper
 */
public interface ArticleFavoriteMapper extends BaseMapper<ArticleFavoriteDO> {

    @Insert("INSERT IGNORE INTO t_article_favorite(article_id, user_uuid, create_time, update_time, is_deleted) "
            + "VALUES(#{articleId}, #{userUuid}, #{now}, #{now}, 0)")
    int insertIgnore(@Param("articleId") Long articleId, @Param("userUuid") String userUuid,
            @Param("now") LocalDateTime now);

    default int activate(Long articleId, String userUuid, LocalDateTime now) {
        return update(null, Wrappers.<ArticleFavoriteDO>lambdaUpdate()
                .set(ArticleFavoriteDO::getIsDeleted, false)
                .set(ArticleFavoriteDO::getUpdateTime, now)
                .eq(ArticleFavoriteDO::getArticleId, articleId)
                .eq(ArticleFavoriteDO::getUserUuid, userUuid)
                .eq(ArticleFavoriteDO::getIsDeleted, true));
    }

    default int deactivate(Long articleId, String userUuid, LocalDateTime now) {
        return update(null, Wrappers.<ArticleFavoriteDO>lambdaUpdate()
                .set(ArticleFavoriteDO::getIsDeleted, true)
                .set(ArticleFavoriteDO::getUpdateTime, now)
                .eq(ArticleFavoriteDO::getArticleId, articleId)
                .eq(ArticleFavoriteDO::getUserUuid, userUuid)
                .eq(ArticleFavoriteDO::getIsDeleted, false));
    }

    default boolean isFavorited(Long articleId, String userUuid) {
        return selectCount(Wrappers.<ArticleFavoriteDO>lambdaQuery()
                .eq(ArticleFavoriteDO::getArticleId, articleId)
                .eq(ArticleFavoriteDO::getUserUuid, userUuid)
                .eq(ArticleFavoriteDO::getIsDeleted, false)) > 0;
    }

    default Page<ArticleFavoriteDO> selectPageList(Long current, Long size, List<Long> articleIds,
            List<String> userUuids, LocalDate startDate, LocalDate endDate) {
        Page<ArticleFavoriteDO> page = new Page<>(current, size);
        return selectPage(page, Wrappers.<ArticleFavoriteDO>lambdaQuery()
                .in(articleIds != null, ArticleFavoriteDO::getArticleId, articleIds)
                .in(userUuids != null, ArticleFavoriteDO::getUserUuid, userUuids)
                .eq(ArticleFavoriteDO::getIsDeleted, false)
                .ge(Objects.nonNull(startDate), ArticleFavoriteDO::getCreateTime, startDate)
                .lt(Objects.nonNull(endDate), ArticleFavoriteDO::getCreateTime,
                        endDate == null ? null : endDate.plusDays(1))
                .orderByDesc(ArticleFavoriteDO::getCreateTime));
    }

    default Long selectActiveCount(List<Long> articleIds, LocalDateTime startTime) {
        return selectCount(Wrappers.<ArticleFavoriteDO>lambdaQuery()
                .in(articleIds != null, ArticleFavoriteDO::getArticleId, articleIds)
                .eq(ArticleFavoriteDO::getIsDeleted, false)
                .ge(Objects.nonNull(startTime), ArticleFavoriteDO::getCreateTime, startTime));
    }
}
