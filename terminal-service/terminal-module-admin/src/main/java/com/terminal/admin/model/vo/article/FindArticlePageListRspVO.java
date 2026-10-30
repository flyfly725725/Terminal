package com.terminal.admin.model.vo.article;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * ClassName: FindArticlePageListRspVO
 * Package: com.terminal.weblog.admin.model.vo.article
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-16 12:21
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindArticlePageListRspVO {

    /**
     * 文章 ID
     */
    private Long id;

    /**
     * 文章标题
     */
    private String title;

    /**
     * 文章封面
     */
    private String cover;

    /**
     * 创建者昵称
     */
    private String creatorNickName;

    /**
     * 浏览量
     */
    private Long readNum;

    /**
     * 点赞量
     */
    private Long likeNum;

    /**
     * 评论量
     */
    private Long commentNum;

    /**
     * 发布时间
     */
    private LocalDateTime createTime;

    /**
     * 是否置顶
     */
    private Boolean isTop;

    /**
     * 是否发布
     */
    private Boolean isPublish;

    /**
     * 文章来源：1原创，2转载，空值表示历史未标注。
     */
    private Integer sourceType;
}
