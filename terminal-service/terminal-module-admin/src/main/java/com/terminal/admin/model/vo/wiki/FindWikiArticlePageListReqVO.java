package com.terminal.admin.model.vo.wiki;

import com.terminal.common.model.BasePageQuery;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 创作者整理知识库时查询尚未选入目录的文章。
 */
@Data
@NoArgsConstructor
public class FindWikiArticlePageListReqVO extends BasePageQuery {

    @NotNull(message = "知识库 ID 不能为空")
    private Long id;

    private String title;

    /**
     * 当前编辑中的目录已选文章，分页前排除。
     */
    private List<Long> excludedArticleIds;
}
