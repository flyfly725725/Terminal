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

    default Page<ArticleCommentDO> selectReplyPage(Long current, Long size, Long rootId) {
        Page<ArticleCommentDO> page = new Page<>(current, size);
        return selectPage(page, Wrappers.<ArticleCommentDO>lambdaQuery()
                .eq(ArticleCommentDO::getRootId, rootId)
                .eq(ArticleCommentDO::getStatus, CommentStatusEnum.NORMAL.getCode())
                .eq(ArticleCommentDO::getIsDeleted, false)
                .orderByAsc(ArticleCommentDO::getCreateTime, ArticleCommentDO::getId));
    }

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

    default int increaseReplyNum(Long rootId) {
        return update(null, Wrappers.<ArticleCommentDO>lambdaUpdate()
                .setSql("reply_num = reply_num + 1")
                .eq(ArticleCommentDO::getId, rootId));
    }

    default int decreaseReplyNum(Long rootId) {
        return update(null, Wrappers.<ArticleCommentDO>lambdaUpdate()
                .setSql("reply_num = GREATEST(reply_num - 1, 0)")
                .eq(ArticleCommentDO::getId, rootId));
    }

    default Long selectNormalCount(List<Long> articleIds, LocalDateTime startTime) {
        return selectCount(Wrappers.<ArticleCommentDO>lambdaQuery()
                .in(articleIds != null, ArticleCommentDO::getArticleId, articleIds)
                .eq(ArticleCommentDO::getStatus, CommentStatusEnum.NORMAL.getCode())
                .eq(ArticleCommentDO::getIsDeleted, false)
                .ge(Objects.nonNull(startTime), ArticleCommentDO::getCreateTime, startTime));
    }
}
