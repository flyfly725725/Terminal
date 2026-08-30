package com.terminal.web.model.vo.comment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 评论分页响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FindCommentPageListRspVO {

    private Long id;
    private Long articleId;
    private Long rootId;
    private Long parentId;
    private String content;
    private String nickname;
    private String avatar;
    private String replyNickname;
    private Integer replyNum;
    private Boolean isMine;
    private Boolean isDeleted;
    private LocalDateTime createTime;
}
