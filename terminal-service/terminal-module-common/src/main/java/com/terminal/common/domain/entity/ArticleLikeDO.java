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
 * 文章点赞实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_article_like")
public class ArticleLikeDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long articleId;

    private String userUuid;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Boolean isDeleted;
}
