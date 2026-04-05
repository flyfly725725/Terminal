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
     * 概要
     */
    private String summary;
    /**
     * 文章正文（HTML�?
     */
    private String content;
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
     * 阅读�?
     */
    private Long readNum;
    /**
     * 标签集合
     */
    private List<FindTagListRspVO> tags;
    /**
     * 上一篇文�?
     */
    private FindPreNextArticleRspVO preArticle;
    /**
     * 下一篇文�?
     */
    private FindPreNextArticleRspVO nextArticle;

    /**
     * 总字�?
     */
    private Integer totalWords;

    /**
     * 阅读时长
     */
    private String readTime;
}
