package com.terminal.web.model.vo.comment;

import lombok.Builder;
import lombok.Data;

/**
 * 根评论和回复所在页。
 */
@Data
@Builder
public class CommentLocationRspVO {
    private Long rootCommentId;
    private Long rootPage;
    private Long replyPage;
}
