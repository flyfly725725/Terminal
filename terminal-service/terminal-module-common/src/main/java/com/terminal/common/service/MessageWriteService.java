package com.terminal.common.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.common.domain.entity.ArticleCommentDO;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.entity.FeedbackDO;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.entity.SysUserRoleDO;
import com.terminal.common.domain.entity.UserMessageDO;
import com.terminal.common.domain.mapper.SysUserMapper;
import com.terminal.common.domain.mapper.SysUserRoleMapper;
import com.terminal.common.domain.mapper.UserMessageMapper;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 在调用方业务事务内记录互动及反馈通知。
 */
@Service
public class MessageWriteService {
    private static final Logger log = LoggerFactory.getLogger(MessageWriteService.class);
    @Resource
    private UserMessageMapper messageMapper;
    @Resource
    private SysUserMapper userMapper;
    @Resource
    private SysUserRoleMapper userRoleMapper;

    /**
     * 为文章作者记录一次有效点赞或收藏。
     *
     * @param article 文章实体类
     * @param actorUuid 操作用户UUID
     * @param sourceId 点赞或收藏记录ID
     * @param favorite 是否为收藏操作
     */
    public void createArticleInteraction(ArticleDO article, String actorUuid, Long sourceId, boolean favorite) {
        if (Objects.equals(article.getAuthorId(), actorUuid) || !receiverExists(article.getAuthorId())) return;
        UserMessageDO message = base(article.getAuthorId(), actorUuid,
                favorite ? "FAVORITE" : "LIKE", favorite ? "ARTICLE_FAVORITE" : "ARTICLE_LIKE");
        message.setArticleId(article.getId());
        message.setSourceId(sourceId);
        message.setArticleTitleSnapshot(article.getTitle());
        messageMapper.insert(message);
    }

    /**
     * 将顶级评论通知作者、回复通知被直接回复的用户。
     *
     * @param article 文章实体类
     * @param comment 文章评论实体
     */
    public void createComment(ArticleDO article, ArticleCommentDO comment) {
        boolean reply = comment.getParentId() != null && comment.getParentId() > 0;
        String receiver = reply ? comment.getReplyUserUuid() : article.getAuthorId();
        if (receiver == null || Objects.equals(receiver, comment.getUserUuid()) || !receiverExists(receiver)) return;
        UserMessageDO message = base(receiver, comment.getUserUuid(), "COMMENT",
                reply ? "COMMENT_REPLY" : "ARTICLE_COMMENT");
        message.setArticleId(article.getId());
        message.setArticleTitleSnapshot(article.getTitle());
        message.setCommentId(comment.getId());
        message.setSourceId(comment.getId());
        message.setParentCommentId(reply ? comment.getParentId() : null);
        message.setRootCommentId(reply ? comment.getRootId() : comment.getId());
        messageMapper.insert(message);
    }

    /**
     * 将新反馈发送给所有正常且有效的管理员，包含管理员提交人本人。
     *
     * @param feedback 用户反馈实体
     */
    public void createFeedbackSubmitted(FeedbackDO feedback) {
        List<SysUserRoleDO> roles = userRoleMapper.selectList(Wrappers.<SysUserRoleDO>lambdaQuery()
                .eq(SysUserRoleDO::getRoleKey, "ADMIN").eq(SysUserRoleDO::getIsDeleted, 0));
        Set<String> uuids = roles.stream().map(SysUserRoleDO::getUserUuid).collect(Collectors.toSet());
        if (uuids.isEmpty()) {
            log.warn("反馈 {} 提交后没有有效管理员接收通知", feedback.getId());
            return;
        }
        List<SysUserDO> admins = userMapper.selectList(Wrappers.<SysUserDO>lambdaQuery()
                .in(SysUserDO::getUuid, uuids).eq(SysUserDO::getState, 0).eq(SysUserDO::getIsDeleted, 0));
        if (admins.isEmpty()) log.warn("反馈 {} 提交后没有正常状态的管理员", feedback.getId());
        SysUserDO sender = userMapper.selectById(feedback.getUserUuid());
        String nickname = sender == null ? "用户已删除" : sender.getNickName();
        for (SysUserDO admin : admins) {
            UserMessageDO message = base(admin.getUuid(), feedback.getUserUuid(), nickname,
                    "SYSTEM", "FEEDBACK_SUBMITTED");
            message.setEventKey("feedback:submitted:" + feedback.getId());
            message.setFeedbackId(feedback.getId());
            message.setFeedbackTitleSnapshot(feedback.getTitle());
            messageMapper.insert(message);
        }
    }

    /**
     * 仅由已确认的真实反馈状态变更调用，通知提交人。
     *
     * @param feedback 用户反馈实体
     * @param actorUuid 操作用户UUID
     */
    public void createFeedbackStatusChanged(FeedbackDO feedback, String actorUuid) {
        UserMessageDO message = base(feedback.getUserUuid(), actorUuid, "SYSTEM", "FEEDBACK_STATUS_CHANGED");
        message.setFeedbackId(feedback.getId());
        message.setFeedbackTitleSnapshot(feedback.getTitle());
        message.setFeedbackStatusSnapshot(feedback.getStatus());
        messageMapper.insert(message);
    }

    /**
     * 构造带发送人昵称快照的基础消息。
     *
     * @param receiver 接收人UUID
     * @param sender 发送人UUID
     * @param category 分类
     * @param type 类型编码
     * @return 每个接收人独立保存的站内消息
     */
    private UserMessageDO base(String receiver, String sender, String category, String type) {
        SysUserDO user = userMapper.selectById(sender);
        return base(receiver, sender, user == null ? "用户已删除" : user.getNickName(), category, type);
    }

    /**
     * 不向已删除或不存在的单人接收人写入新通知。
     *
     * @param receiver 接收人UUID
     * @return 接收人是否存在且可接收通知
     */
    private boolean receiverExists(String receiver) {
        if (receiver == null) return false;
        SysUserDO user = userMapper.selectById(receiver);
        return user != null && !Objects.equals(user.getIsDeleted(), 1)
                && !Objects.equals(user.getState(), 2);
    }

    /**
     * 管理员群发时复用一次查询得到的提交人昵称。
     *
     * @param receiver 接收人UUID
     * @param sender 发送人UUID
     * @param nickname 昵称
     * @param category 分类
     * @param type 类型编码
     * @return 每个接收人独立保存的站内消息
     */
    private UserMessageDO base(String receiver, String sender, String nickname, String category, String type) {
        LocalDateTime now = LocalDateTime.now();
        return UserMessageDO.builder().receiverUuid(receiver).senderUuid(sender).category(category)
                .messageType(type).senderNicknameSnapshot(nickname)
                .isRead(false).isDeleted(false).createTime(now).updateTime(now).build();
    }
}
