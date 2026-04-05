package com.terminal.admin.model.vo.wiki;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * ClassName: FindWikiCatalogListReqVO
 * Package: com.terminal.admin.model.vo.wiki
 * Description:
 *
 * @Author: Smile
 * @Create: 25-12-17 21:10
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("查询知识库目录列表请求参数")
public class FindWikiCatalogListReqVO {

    @NotNull(message = "id不能为空")
    private Long id;

}
