package com.terminal.web.model.vo.article;

import com.terminal.web.model.vo.tag.FindTagListRspVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ClassName: FindArticleDetailRspVO
 * Package: com.terminal.weblog.web.model.vo.article
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-24 23:43
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindArticleDetailRspVO {

    /**
     * 文章标题
     */
    private String title;

    /**
     * 文章来源：1原创，2转载，空值表示历史未标注。
     */
    private Integer sourceType;

    /**
     * 转载原文链接。
     */
    private String sourceUrl;

    /**
     * 作者昵称
     */
    private String author;

    /**
     * 作者头像
     */
    private String authorAvatar;

    /**
     * 作者简介
     */
    private String authorRemark;

    /**
     * 作者性别
     */
    private String authorGender;

    /**
     * 作者职业
     */
    private String authorOccupation;

    /**
     * 概要
     */
    private String summary;
    /**
     * 文章正文（HTML)
     */
    private String content;
    /**
     * 文章正文（原始 Markdown）
     */
    private String markdownContent;
    /**
     * 发布时间
     */
    private LocalDateTime createTime;
    /**
     * 分类 ID
     */
    private Long categoryId;
    /**
     * 分类名称
     */
    private String categoryName;
    /**
     * 阅读量
     */
    private Long readNum;

    /**
     * 评论数
     */
    private Long commentNum;

    /**
     * 点赞数
     */
    private Long likeNum;

    /**
     * 收藏数
     */
    private Long favoriteNum;

    /**
     * 当前用户是否已点赞
     */
    private Boolean isLiked;

    /**
     * 当前用户是否已收藏
     */
    private Boolean isFavorited;

    /**
     * 当前请求是否已登录
     */
    private Boolean isLoggedIn;

    /**
     * 当前登录用户是否为具备编辑权限的文章作者。
     */
    private Boolean canEdit;

    /**
     * 标签集合
     */
    private List<FindTagListRspVO> tags;
    /**
     * 上一篇文章
     */
    private FindPreNextArticleRspVO preArticle;
    /**
     * 下一篇文章
     */
    private FindPreNextArticleRspVO nextArticle;

    /**
     * 总字数
     */
    private Integer totalWords;

    /**
     * 阅读时长
     */
    private String readTime;
}
