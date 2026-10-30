package com.terminal.web.model.vo.article;

import com.terminal.web.model.vo.tag.FindTagListRspVO;
import com.terminal.web.model.vo.category.FindCategoryListRspVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ClassName: FindIndexArticlePageListRspVO
 * Package: com.terminal.weblog.web.model.vo.article
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-17 20:20
 * @Version 1.0
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FindIndexArticlePageListRspVO {

    private Long id;

    /**
     * 封面
     */
    private String cover;

    /**
     * 标题
     */
    private String title;

    /**
     * 文章来源：1原创，2转载，空值表示历史未标注。
     */
    private Integer sourceType;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 文章分类
     */
    private FindCategoryListRspVO category;

    /**
     * 文章标签
     */
    private List<FindTagListRspVO> tags;

    /**
     * 是否置顶
     */
    private Boolean isTop;

    /**
     * 阅读数
     */
    private Integer readNum;

    /**
     * 作者
     */
    private String author;

    /**
     * 作者头像
     */
    private String authorAvatar;
}
