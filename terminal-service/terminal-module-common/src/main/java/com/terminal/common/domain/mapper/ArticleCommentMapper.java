package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.ArticleCommentDO;
import com.terminal.common.enums.comment.CommentStatusEnum;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 文章评论 Mapper
 */
public interface ArticleCommentMapper extends BaseMapper<ArticleCommentDO> {

    /**
     * 分页查询正常楼层，保留已删除但仍有可见回复的楼层。
     *
     * @param current 当前页码
     * @param size 每页数量
     * @param articleId 文章ID
     * @return 顶级评论分页结果
     */
    default Page<ArticleCommentDO> selectRootPage(Long current, Long size, Long articleId) {
        Page<ArticleCommentDO> page = new Page<>(current, size);
        return selectPage(page, Wrappers.<ArticleCommentDO>lambdaQuery()
                .eq(ArticleCommentDO::getArticleId, articleId)
                .eq(ArticleCommentDO::getRootId, 0L)
                .eq(ArticleCommentDO::getStatus, CommentStatusEnum.NORMAL.getCode())
                .and(wrapper -> wrapper.eq(ArticleCommentDO::getIsDeleted, false)
                        .or().gt(ArticleCommentDO::getReplyNum, 0))
                .orderByDesc(ArticleCommentDO::getCreateTime, ArticleCommentDO::getId));
    }

    /**
     * 按发布时间正序查询楼层下正常且未删除的回复。
     *
     * @param current 当前页码
     * @param size 每页数量
     * @param rootId 顶级评论ID
     * @return 回复分页结果
     */
    default Page<ArticleCommentDO> selectReplyPage(Long current, Long size, Long rootId) {
        Page<ArticleCommentDO> page = new Page<>(current, size);
        return selectPage(page, Wrappers.<ArticleCommentDO>lambdaQuery()
                .eq(ArticleCommentDO::getRootId, rootId)
                .eq(ArticleCommentDO::getStatus, CommentStatusEnum.NORMAL.getCode())
                .eq(ArticleCommentDO::getIsDeleted, false)
                .orderByAsc(ArticleCommentDO::getCreateTime, ArticleCommentDO::getId));
    }

    /**
     * 按文章、用户、审核状态和日期筛选评论，供后台分页管理。
     *
     * @param current 当前页码
     * @param size 每页数量
     * @param articleIds 文章ID列表，为空值时不限制文章
     * @param userUuids 用户UUID列表，为空值时不限制用户
     * @param status 评论审核状态
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 评论管理分页结果
     */
    default Page<ArticleCommentDO> selectManagePage(Long current, Long size, List<Long> articleIds,
            List<String> userUuids, Integer status, LocalDate startDate, LocalDate endDate) {
        Page<ArticleCommentDO> page = new Page<>(current, size);
        return selectPage(page, Wrappers.<ArticleCommentDO>lambdaQuery()
                .in(articleIds != null, ArticleCommentDO::getArticleId, articleIds)
                .in(userUuids != null, ArticleCommentDO::getUserUuid, userUuids)
                .eq(Objects.nonNull(status), ArticleCommentDO::getStatus, status)
                .ge(Objects.nonNull(startDate), ArticleCommentDO::getCreateTime, startDate)
                .lt(Objects.nonNull(endDate), ArticleCommentDO::getCreateTime,
                        endDate == null ? null : endDate.plusDays(1))
                .orderByDesc(ArticleCommentDO::getCreateTime));
    }

    /**
     * 新增或恢复可见回复后增加楼层回复数。
     *
     * @param rootId 顶级评论ID
     * @return 更新记录数
     */
    default int increaseReplyNum(Long rootId) {
        return update(null, Wrappers.<ArticleCommentDO>lambdaUpdate()
                .setSql("reply_num = reply_num + 1")
                .eq(ArticleCommentDO::getId, rootId));
    }

    /**
     * 删除或隐藏可见回复后扣减楼层回复数，最低保留零。
     *
     * @param rootId 顶级评论ID
     * @return 更新记录数
     */
    default int decreaseReplyNum(Long rootId) {
        return update(null, Wrappers.<ArticleCommentDO>lambdaUpdate()
                .setSql("reply_num = GREATEST(reply_num - 1, 0)")
                .eq(ArticleCommentDO::getId, rootId));
    }

    /**
     * 统计指定文章范围内正常且未删除的评论，可按起始时间限制。
     *
     * @param articleIds 文章ID列表，为空值时统计全部文章
     * @param startTime 起始时间，为空值时不限制时间
     * @return 正常评论数量
     */
    default Long selectNormalCount(List<Long> articleIds, LocalDateTime startTime) {
        return selectCount(Wrappers.<ArticleCommentDO>lambdaQuery()
                .in(articleIds != null, ArticleCommentDO::getArticleId, articleIds)
                .eq(ArticleCommentDO::getStatus, CommentStatusEnum.NORMAL.getCode())
                .eq(ArticleCommentDO::getIsDeleted, false)
                .ge(Objects.nonNull(startTime), ArticleCommentDO::getCreateTime, startTime));
    }
}
