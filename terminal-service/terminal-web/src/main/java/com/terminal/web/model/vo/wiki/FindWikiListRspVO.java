package com.terminal.web.model.vo.wiki;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * ClassName: FindWikiListRspVO
 * Package: com.terminal.web.model.vo.wiki
 * Description:
 *
 * @Author: Smile
 * @Create: 26-1-15 9:27
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindWikiListRspVO {

    private Long id;
    private String cover;
    private String title;
    private String summary;

    /**
     * 文章数量
     */
    private Long articleCount;

    /**
     * 是否置顶
     */
    private Boolean isTop;

    /**
     * 第一篇文章 ID
     */
    private Long firstArticleId;
}
