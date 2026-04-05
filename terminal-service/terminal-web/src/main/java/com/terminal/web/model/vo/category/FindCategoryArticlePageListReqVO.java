package com.terminal.web.model.vo.category;

import com.terminal.common.model.BasePageQuery;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * ClassName: FindCategoryArticlePageListReqVO
 * Package: com.terminal.weblog.web.model.vo.category
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-24 20:48
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindCategoryArticlePageListReqVO extends BasePageQuery {

    /**
     * 分类 ID
     */
    @NotNull(message = "分类 ID 不能为空")
    private Long id;
}
