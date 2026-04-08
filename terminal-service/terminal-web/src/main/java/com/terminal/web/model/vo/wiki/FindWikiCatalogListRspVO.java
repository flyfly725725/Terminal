package com.terminal.web.model.vo.wiki;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * ClassName: FindWikiCatalogListRspVO
 * Package: com.terminal.web.model.vo.wiki
 * Description:
 *
 * @Author: Smile
 * @Create: 26-1-20 14:16
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindWikiCatalogListRspVO {

    /**
     * 知识库目录ID
     */
    private Long id;

    private Long articleId;

    private String title;

    private Integer level;

    /**
     * 二级目录
     */
    private List<FindWikiCatalogListRspVO> children;

}
