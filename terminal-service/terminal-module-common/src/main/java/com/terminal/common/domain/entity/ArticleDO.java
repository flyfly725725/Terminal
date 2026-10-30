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
 * ClassName: ArticleDO
 * Package: com.terminal.weblog.common.domain.entity
 * Description:
 * 文章实体类
 * @Author: Smile
 * @Create: 25-8-13 21:10
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("t_article")
public class ArticleDO {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String cover;

    private String summary;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Boolean isDeleted;

    private Long readNum;

    private Long commentNum;

    private Long likeNum;

    private Long favoriteNum;

    private Integer weight;

    private Integer type;

    /**
     * 文章来源：1原创，2转载，空值表示历史未标注。
     */
    private Integer sourceType;

    /**
     * 转载原文链接。
     */
    private String sourceUrl;

    private Integer status;

    /**
     * 作者UUID
     */
    private String authorId;

    /**
     * 创建人UUID
     */
    private String createBy;

    /**
     * 更新人UUID
     */
    private String updateBy;
}
