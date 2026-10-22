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

    /**
     * 首次点赞时插入记录；已有记录交由恢复方法处理。
     *
     * @param articleId 文章ID
     * @param userUuid 用户UUID
     * @param now 操作时间
     * @return 新增记录数
     */
    @Insert("INSERT IGNORE INTO t_article_like(article_id, user_uuid, create_time, update_time, is_deleted) "
            + "VALUES(#{articleId}, #{userUuid}, #{now}, #{now}, 0)")
    int insertIgnore(@Param("articleId") Long articleId, @Param("userUuid") String userUuid,
            @Param("now") LocalDateTime now);

    /**
     * 恢复当前用户已取消的点赞，返回实际更新行数。
     *
     * @param articleId 文章ID
     * @param userUuid 用户UUID
     * @param now 操作时间
     * @return 更新记录数
     */
    default int activate(Long articleId, String userUuid, LocalDateTime now) {
        return update(null, Wrappers.<ArticleLikeDO>lambdaUpdate()
                .set(ArticleLikeDO::getIsDeleted, false)
                .set(ArticleLikeDO::getUpdateTime, now)
                .eq(ArticleLikeDO::getArticleId, articleId)
                .eq(ArticleLikeDO::getUserUuid, userUuid)
                .eq(ArticleLikeDO::getIsDeleted, true));
    }

    /**
     * 取消当前用户的有效点赞，返回实际更新行数。
     *
     * @param articleId 文章ID
     * @param userUuid 用户UUID
     * @param now 操作时间
     * @return 更新记录数
     */
    default int deactivate(Long articleId, String userUuid, LocalDateTime now) {
        return update(null, Wrappers.<ArticleLikeDO>lambdaUpdate()
                .set(ArticleLikeDO::getIsDeleted, true)
                .set(ArticleLikeDO::getUpdateTime, now)
                .eq(ArticleLikeDO::getArticleId, articleId)
                .eq(ArticleLikeDO::getUserUuid, userUuid)
                .eq(ArticleLikeDO::getIsDeleted, false));
    }

    /**
     * 判断当前用户是否仍对文章保持点赞状态。
     *
     * @param articleId 文章ID
     * @param userUuid 用户UUID
     * @return 是否已点赞
     */
    default boolean isLiked(Long articleId, String userUuid) {
        return selectCount(Wrappers.<ArticleLikeDO>lambdaQuery()
                .eq(ArticleLikeDO::getArticleId, articleId)
                .eq(ArticleLikeDO::getUserUuid, userUuid)
                .eq(ArticleLikeDO::getIsDeleted, false)) > 0;
    }

    /**
     * 按文章、用户和日期筛选有效点赞，供后台分页管理。
     *
     * @param current 当前页码
     * @param size 每页数量
     * @param articleIds 文章ID列表，为空值时不限制文章
     * @param userUuids 用户UUID列表，为空值时不限制用户
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 有效点赞分页结果
     */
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

    /**
     * 统计指定文章范围内的有效点赞，可按起始时间限制。
     *
     * @param articleIds 文章ID列表，为空值时统计全部文章
     * @param startTime 起始时间，为空值时不限制时间
     * @return 有效点赞数量
     */
    default Long selectActiveCount(List<Long> articleIds, LocalDateTime startTime) {
        return selectCount(Wrappers.<ArticleLikeDO>lambdaQuery()
                .in(articleIds != null, ArticleLikeDO::getArticleId, articleIds)
                .eq(ArticleLikeDO::getIsDeleted, false)
                .ge(Objects.nonNull(startTime), ArticleLikeDO::getCreateTime, startTime));
    }
}
