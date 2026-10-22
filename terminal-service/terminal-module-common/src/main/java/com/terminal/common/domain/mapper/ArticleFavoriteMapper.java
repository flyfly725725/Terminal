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

    /**
     * 首次收藏文章时插入收藏记录，忽略已存在记录以避免重复收藏。
     *
     * @param articleId 文章ID
     * @param userUuid 用户UUID
     * @param now 操作时间
     * @return 新增收藏记录数，记录已存在时为零
     */
    @Insert("INSERT IGNORE INTO t_article_favorite(article_id, user_uuid, create_time, update_time, is_deleted) "
            + "VALUES(#{articleId}, #{userUuid}, #{now}, #{now}, 0)")
    int insertIgnore(@Param("articleId") Long articleId, @Param("userUuid") String userUuid,
            @Param("now") LocalDateTime now);

    /**
     * 恢复当前用户已取消的收藏，返回实际更新行数。
     *
     * @param articleId 文章ID
     * @param userUuid 用户UUID
     * @param now 操作时间
     * @return 更新记录数
     */
    default int activate(Long articleId, String userUuid, LocalDateTime now) {
        return update(null, Wrappers.<ArticleFavoriteDO>lambdaUpdate()
                .set(ArticleFavoriteDO::getIsDeleted, false)
                .set(ArticleFavoriteDO::getUpdateTime, now)
                .eq(ArticleFavoriteDO::getArticleId, articleId)
                .eq(ArticleFavoriteDO::getUserUuid, userUuid)
                .eq(ArticleFavoriteDO::getIsDeleted, true));
    }

    /**
     * 取消当前用户的有效收藏，返回实际更新行数。
     *
     * @param articleId 文章ID
     * @param userUuid 用户UUID
     * @param now 操作时间
     * @return 更新记录数
     */
    default int deactivate(Long articleId, String userUuid, LocalDateTime now) {
        return update(null, Wrappers.<ArticleFavoriteDO>lambdaUpdate()
                .set(ArticleFavoriteDO::getIsDeleted, true)
                .set(ArticleFavoriteDO::getUpdateTime, now)
                .eq(ArticleFavoriteDO::getArticleId, articleId)
                .eq(ArticleFavoriteDO::getUserUuid, userUuid)
                .eq(ArticleFavoriteDO::getIsDeleted, false));
    }

    /**
     * 判断当前用户是否仍收藏该文章。
     *
     * @param articleId 文章ID
     * @param userUuid 用户UUID
     * @return 是否已收藏
     */
    default boolean isFavorited(Long articleId, String userUuid) {
        return selectCount(Wrappers.<ArticleFavoriteDO>lambdaQuery()
                .eq(ArticleFavoriteDO::getArticleId, articleId)
                .eq(ArticleFavoriteDO::getUserUuid, userUuid)
                .eq(ArticleFavoriteDO::getIsDeleted, false)) > 0;
    }

    /**
     * 按文章、用户和日期筛选有效收藏，供后台分页管理。
     *
     * @param current 当前页码
     * @param size 每页数量
     * @param articleIds 文章ID列表，为空值时不限制文章
     * @param userUuids 用户UUID列表，为空值时不限制用户
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 有效收藏分页结果
     */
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

    /**
     * 统计指定文章范围内的有效收藏，可按起始时间限制。
     *
     * @param articleIds 文章ID列表，为空值时统计全部文章
     * @param startTime 起始时间，为空值时不限制时间
     * @return 有效收藏数量
     */
    default Long selectActiveCount(List<Long> articleIds, LocalDateTime startTime) {
        return selectCount(Wrappers.<ArticleFavoriteDO>lambdaQuery()
                .in(articleIds != null, ArticleFavoriteDO::getArticleId, articleIds)
                .eq(ArticleFavoriteDO::getIsDeleted, false)
                .ge(Objects.nonNull(startTime), ArticleFavoriteDO::getCreateTime, startTime));
    }
}
