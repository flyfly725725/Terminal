package com.terminal.common.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 每个接收人独立保存的站内消息。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_user_message")
public class UserMessageDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String receiverUuid;
    private String senderUuid;
    private String category;
    private String messageType;
    private String eventKey;
    private Long sourceId;
    private Long articleId;
    private Long commentId;
    private Long parentCommentId;
    private Long rootCommentId;
    private Long feedbackId;
    private Integer feedbackStatusSnapshot;
    private String senderNicknameSnapshot;
    private String articleTitleSnapshot;
    private String feedbackTitleSnapshot;
    private Boolean isRead;
    private LocalDateTime readTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Boolean isDeleted;
}
