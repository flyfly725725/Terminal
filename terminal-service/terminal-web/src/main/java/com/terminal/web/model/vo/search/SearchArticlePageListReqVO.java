package com.terminal.web.model.vo.search;

import com.terminal.common.model.BasePageQuery;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * ClassName: SearchArticlePageListReqVO
 * Package: com.terminal.web.model.vo.search
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-15 21:53
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "文章搜索 VO")
public class SearchArticlePageListReqVO extends BasePageQuery {
    /**
     * 查询关键�?
     */
    @NotBlank(message = "搜索关键词不能为空")
    private String word;
}
