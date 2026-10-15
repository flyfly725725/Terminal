package com.terminal.web.model.vo.message;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息中心列表项。
 */
@Data
@Builder
public class MessageItemRspVO {
    private Long id;
    private String category;
    private String messageType;
    private String displayText;
    private String senderUuid;
    private String senderNickname;
    private String senderAvatar;
    private Long articleId;
    private String articleTitle;
    private Long commentId;
    private Long parentCommentId;
    private Long rootCommentId;
    private Long feedbackId;
    private String feedbackTitle;
    private Integer feedbackStatus;
    private String commentContent;
    private Boolean commentAvailable;
    private Boolean isRead;
    private LocalDateTime createTime;
}
