package com.terminal.web.model.vo.article;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClassName: FindArticleDetailReqVO
 * Package: com.terminal.weblog.web.model.vo.article
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-24 23:42
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "查询文章详情 VO")
public class FindArticleDetailReqVO {

    /**
     * 文章 ID
     */
    private Long articleId;

    /**
     * 是否返回原始 Markdown 正文
     */
    private Boolean markdownOnly;

    /**
     * 是否从管理列表预览
     */
    private Boolean preview;

}
