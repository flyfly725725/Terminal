package com.terminal.web.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.ArticleCommentDO;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.entity.UserMessageDO;
import com.terminal.common.domain.mapper.ArticleCommentMapper;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.domain.mapper.SysUserMapper;
import com.terminal.common.domain.mapper.UserMessageMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.enums.article.ArticleStatusEnum;
import com.terminal.common.enums.comment.CommentStatusEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.message.MessageItemRspVO;
import com.terminal.web.model.vo.message.MessagePageReqVO;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 当前登录用户的站内消息查询和已读操作。
 */
@Service
public class MessageService {
    private static final Set<String> CATEGORIES = Set.of("ALL", "LIKE", "FAVORITE", "COMMENT", "SYSTEM");

    @Resource
    private UserMessageMapper messageMapper;
    @Resource
    private ArticleCommentMapper commentMapper;
    @Resource
    private ArticleMapper articleMapper;
    @Resource
    private SysUserMapper sysUserMapper;

    /**
     * 一次查询全部展示分类的未读数。
     *
     * @return 一次查询全部展示分类的未读数结果
     */
    public Result<Map<String, Long>> findUnreadSummary() {
        Map<String, Long> summary = new HashMap<>();
        summary.put("like", 0L);
        summary.put("favorite", 0L);
        summary.put("comment", 0L);
        summary.put("system", 0L);
        for (Map<String, Object> row : messageMapper.selectUnreadSummary(StpUtil.getLoginIdAsString())) {
            String key = String.valueOf(row.get("category")).toLowerCase();
            if (summary.containsKey(key)) summary.put(key, ((Number) row.get("total")).longValue());
        }
        summary.put("total", summary.get("like") + summary.get("favorite")
                + summary.get("comment") + summary.get("system"));
        return Result.success(summary);
    }

    /**
     * 按接收人与分类分页，并批量读取仍可见的评论正文。
     *
     * @param req 当前用户消息分页筛选
     * @return 消息中心列表项
     */
    public PageResult<MessageItemRspVO> findPageList(MessagePageReqVO req) {
        String category = normalizeCategory(req.getCategory());
        if (req.getCurrent() == null || req.getCurrent() < 1 || req.getSize() == null
                || req.getSize() < 1 || req.getSize() > 50) throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
        LambdaQueryWrapper<UserMessageDO> query = Wrappers.<UserMessageDO>lambdaQuery()
                .eq(UserMessageDO::getReceiverUuid, StpUtil.getLoginIdAsString())
                .eq(UserMessageDO::getIsDeleted, false);
        if ("LIKE".equals(category) || "FAVORITE".equals(category)) {
            query.eq(UserMessageDO::getMessageType,
                    "LIKE".equals(category) ? "ARTICLE_LIKE" : "ARTICLE_FAVORITE");
        } else if (!"ALL".equals(category)) {
            query.eq(UserMessageDO::getCategory, category);
        }
        query.eq(Boolean.TRUE.equals(req.getOnlyUnread()), UserMessageDO::getIsRead, false)
                .orderByDesc(UserMessageDO::getCreateTime, UserMessageDO::getId);
        Page<UserMessageDO> page = messageMapper.selectPage(new Page<>(req.getCurrent(), req.getSize()), query);
        List<Long> commentIds = page.getRecords().stream().map(UserMessageDO::getCommentId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, ArticleCommentDO> comments = commentIds.isEmpty() ? Collections.emptyMap()
                : commentMapper.selectBatchIds(commentIds).stream()
                        .collect(Collectors.toMap(ArticleCommentDO::getId, item -> item));
        List<Long> rootIds = comments.values().stream().map(ArticleCommentDO::getRootId)
                .filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        Map<Long, ArticleCommentDO> roots = rootIds.isEmpty() ? Collections.emptyMap()
                : commentMapper.selectBatchIds(rootIds).stream()
                        .collect(Collectors.toMap(ArticleCommentDO::getId, item -> item));
        List<Long> articleIds = page.getRecords().stream().filter(item -> item.getCommentId() != null)
                .map(UserMessageDO::getArticleId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, ArticleDO> articles = articleIds.isEmpty() ? Collections.emptyMap()
                : articleMapper.selectBatchIds(articleIds).stream()
                        .collect(Collectors.toMap(ArticleDO::getId, item -> item));
        List<String> senderUuids = page.getRecords().stream()
                .filter(item -> !"SYSTEM".equals(item.getCategory()))
                .map(UserMessageDO::getSenderUuid).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<String, String> senderAvatars = senderUuids.isEmpty() ? Collections.emptyMap()
                : sysUserMapper.selectList(Wrappers.<SysUserDO>lambdaQuery()
                        .in(SysUserDO::getUuid, senderUuids)
                        .select(SysUserDO::getUuid, SysUserDO::getAvatar)).stream()
                        .filter(user -> user.getAvatar() != null)
                        .collect(Collectors.toMap(SysUserDO::getUuid, SysUserDO::getAvatar));
        List<MessageItemRspVO> data = page.getRecords().stream()
                .map(message -> toItem(message, comments, roots, articles, senderAvatars))
                .collect(Collectors.toList());
        return PageResult.success(page, data);
    }

    /**
     * 只允许消息所属的接收人将其标记为已读。
     *
     * @param id 消息ID
     * @return 操作结果
     */
    public Result<Void> readMessage(Long id) {
        messageMapper.update(null, Wrappers.<UserMessageDO>lambdaUpdate()
                .set(UserMessageDO::getIsRead, true).set(UserMessageDO::getReadTime, LocalDateTime.now())
                .eq(UserMessageDO::getId, id).eq(UserMessageDO::getReceiverUuid, StpUtil.getLoginIdAsString())
                .eq(UserMessageDO::getIsDeleted, false).eq(UserMessageDO::getIsRead, false));
        return Result.success();
    }

    /**
     * 一次更新当前用户指定分类的全部未读消息。
     *
     * @param selectedCategory 选中的消息分类
     * @return 操作结果
     */
    public Result<Void> readAll(String selectedCategory) {
        String category = normalizeCategory(selectedCategory);
        LambdaUpdateWrapper<UserMessageDO> update = Wrappers.<UserMessageDO>lambdaUpdate()
                .set(UserMessageDO::getIsRead, true).set(UserMessageDO::getReadTime, LocalDateTime.now())
                .eq(UserMessageDO::getReceiverUuid, StpUtil.getLoginIdAsString())
                .eq(UserMessageDO::getIsDeleted, false).eq(UserMessageDO::getIsRead, false);
        if ("LIKE".equals(category) || "FAVORITE".equals(category)) {
            update.eq(UserMessageDO::getMessageType,
                    "LIKE".equals(category) ? "ARTICLE_LIKE" : "ARTICLE_FAVORITE");
        } else if (!"ALL".equals(category)) {
            update.eq(UserMessageDO::getCategory, category);
        }
        messageMapper.update(null, update);
        return Result.success();
    }

    /**
     * 拒绝未知分类，ALL 仅用于查询条件。
     *
     * @param category 分类
     * @return 有效的消息分类编码
     */
    private String normalizeCategory(String category) {
        String normalized = category == null || category.isBlank() ? "ALL" : category;
        if (!CATEGORIES.contains(normalized)) throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
        return normalized;
    }

    /**
     * 组装不包含评论历史正文的消息展示内容。
     *
     * @param message 每个接收人独立保存的站内消息
     * @param comments 评论实体映射
     * @param roots 顶级评论实体映射
     * @param articles 文章实体映射
     * @param senderAvatars 发送人头像映射
     * @return 消息中心列表项
     */
    private MessageItemRspVO toItem(UserMessageDO message, Map<Long, ArticleCommentDO> comments,
            Map<Long, ArticleCommentDO> roots, Map<Long, ArticleDO> articles, Map<String, String> senderAvatars) {
        String name = message.getSenderNicknameSnapshot() == null ? "用户" : message.getSenderNicknameSnapshot();
        String title = message.getArticleTitleSnapshot() == null ? "文章" : message.getArticleTitleSnapshot();
        String feedbackTitle = message.getFeedbackTitleSnapshot() == null ? "反馈" : message.getFeedbackTitleSnapshot();
        String display;
        switch (message.getMessageType()) {
            case "ARTICLE_LIKE": display = name + "点赞了您的文章《" + title + "》"; break;
            case "ARTICLE_FAVORITE": display = name + "收藏了您的文章《" + title + "》"; break;
            case "ARTICLE_COMMENT": display = name + "评论了您的文章《" + title + "》"; break;
            case "COMMENT_REPLY": display = name + "回复了您在《" + title + "》下的评论"; break;
            case "FEEDBACK_SUBMITTED": display = name + "提交了反馈《" + feedbackTitle + "》"; break;
            case "FEEDBACK_STATUS_CHANGED": display = "您反馈的《" + feedbackTitle + "》状态已修改为："
                    + feedbackStatus(message.getFeedbackStatusSnapshot()); break;
            default: display = "新消息";
        }
        ArticleCommentDO comment = comments.get(message.getCommentId());
        ArticleCommentDO root = comment == null || comment.getRootId() == null
                || comment.getRootId() == 0 ? null : roots.get(comment.getRootId());
        ArticleDO article = articles.get(message.getArticleId());
        Boolean available = message.getCommentId() == null ? null : comment != null
                && !Boolean.TRUE.equals(comment.getIsDeleted())
                && Objects.equals(comment.getStatus(), CommentStatusEnum.NORMAL.getCode())
                && article != null && !Boolean.TRUE.equals(article.getIsDeleted())
                && Objects.equals(article.getStatus(), ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode())
                && (comment.getRootId() == null || comment.getRootId() == 0
                || root != null && Objects.equals(root.getStatus(), CommentStatusEnum.NORMAL.getCode()));
        String category = "ARTICLE_FAVORITE".equals(message.getMessageType()) ? "FAVORITE"
                : "ARTICLE_LIKE".equals(message.getMessageType()) ? "LIKE" : message.getCategory();
        return MessageItemRspVO.builder().id(message.getId()).category(category)
                .messageType(message.getMessageType()).displayText(display)
                .senderUuid(message.getSenderUuid()).senderNickname(message.getSenderNicknameSnapshot())
                .senderAvatar(senderAvatars.get(message.getSenderUuid()))
                .articleId(message.getArticleId()).articleTitle(message.getArticleTitleSnapshot())
                .commentId(message.getCommentId()).parentCommentId(message.getParentCommentId())
                .rootCommentId(message.getRootCommentId()).feedbackId(message.getFeedbackId())
                .feedbackTitle(message.getFeedbackTitleSnapshot())
                .feedbackStatus(message.getFeedbackStatusSnapshot())
                .commentContent(Boolean.TRUE.equals(available) ? comment.getContent() : null)
                .commentAvailable(available).isRead(message.getIsRead()).createTime(message.getCreateTime()).build();
    }

    /**
     * 将处理状态快照转为可读文案。
     *
     * @param status 状态编码
     * @return 反馈处理状态的展示文案
     */
    private String feedbackStatus(Integer status) {
        if (Objects.equals(status, 1)) return "待处理";
        if (Objects.equals(status, 2)) return "处理中";
        if (Objects.equals(status, 3)) return "已完成";
        if (Objects.equals(status, 4)) return "已关闭";
        return "未知状态";
    }
}
