package com.terminal.admin.model.vo.interaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 评论管理分页响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FindCommentPageListRspVO {

    private Long id;
    private Long articleId;
    private String articleTitle;
    private Long rootId;
    private Long parentId;
    private String content;
    private Integer status;
    private Boolean isDeleted;
    private String userUuid;
    private String nickname;
    private String avatar;
    private String email;
    private String ipAddress;
    private LocalDateTime createTime;
}
