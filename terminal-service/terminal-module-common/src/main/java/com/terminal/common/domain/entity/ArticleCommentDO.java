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
 * 文章评论实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_article_comment")
public class ArticleCommentDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long articleId;

    private String userUuid;

    private Long rootId;

    private Long parentId;

    private String replyUserUuid;

    private String content;

    private Integer status;

    private Integer replyNum;

    private String ipAddress;

    private String auditBy;

    private LocalDateTime auditTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Boolean isDeleted;
}
