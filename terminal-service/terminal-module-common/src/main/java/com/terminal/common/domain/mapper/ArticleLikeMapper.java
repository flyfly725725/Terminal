package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.ArticleLikeDO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 文章点赞 Mapper
 */
public interface ArticleLikeMapper extends BaseMapper<ArticleLikeDO> {

    @Insert("INSERT IGNORE INTO t_article_like(article_id, user_uuid, create_time, update_time, is_deleted) "
            + "VALUES(#{articleId}, #{userUuid}, #{now}, #{now}, 0)")
    int insertIgnore(@Param("articleId") Long articleId, @Param("userUuid") String userUuid,
            @Param("now") LocalDateTime now);

    default int activate(Long articleId, String userUuid, LocalDateTime now) {
        return update(null, Wrappers.<ArticleLikeDO>lambdaUpdate()
                .set(ArticleLikeDO::getIsDeleted, false)
                .set(ArticleLikeDO::getUpdateTime, now)
                .eq(ArticleLikeDO::getArticleId, articleId)
                .eq(ArticleLikeDO::getUserUuid, userUuid)
                .eq(ArticleLikeDO::getIsDeleted, true));
    }

    default int deactivate(Long articleId, String userUuid, LocalDateTime now) {
        return update(null, Wrappers.<ArticleLikeDO>lambdaUpdate()
                .set(ArticleLikeDO::getIsDeleted, true)
                .set(ArticleLikeDO::getUpdateTime, now)
                .eq(ArticleLikeDO::getArticleId, articleId)
                .eq(ArticleLikeDO::getUserUuid, userUuid)
                .eq(ArticleLikeDO::getIsDeleted, false));
    }

    default boolean isLiked(Long articleId, String userUuid) {
        return selectCount(Wrappers.<ArticleLikeDO>lambdaQuery()
                .eq(ArticleLikeDO::getArticleId, articleId)
                .eq(ArticleLikeDO::getUserUuid, userUuid)
                .eq(ArticleLikeDO::getIsDeleted, false)) > 0;
    }

    default Page<ArticleLikeDO> selectPageList(Long current, Long size, List<Long> articleIds,
            List<String> userUuids, LocalDate startDate, LocalDate endDate) {
        Page<ArticleLikeDO> page = new Page<>(current, size);
        return selectPage(page, Wrappers.<ArticleLikeDO>lambdaQuery()
                .in(articleIds != null, ArticleLikeDO::getArticleId, articleIds)
                .in(userUuids != null, ArticleLikeDO::getUserUuid, userUuids)
                .eq(ArticleLikeDO::getIsDeleted, false)
                .ge(Objects.nonNull(startDate), ArticleLikeDO::getCreateTime, startDate)
                .lt(Objects.nonNull(endDate), ArticleLikeDO::getCreateTime,
                        endDate == null ? null : endDate.plusDays(1))
                .orderByDesc(ArticleLikeDO::getCreateTime));
    }

    default Long selectActiveCount(List<Long> articleIds, LocalDateTime startTime) {
        return selectCount(Wrappers.<ArticleLikeDO>lambdaQuery()
                .in(articleIds != null, ArticleLikeDO::getArticleId, articleIds)
                .eq(ArticleLikeDO::getIsDeleted, false)
                .ge(Objects.nonNull(startTime), ArticleLikeDO::getCreateTime, startTime));
    }
}
