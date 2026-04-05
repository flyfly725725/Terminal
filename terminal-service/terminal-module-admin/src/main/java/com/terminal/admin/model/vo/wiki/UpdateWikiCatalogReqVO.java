package com.terminal.admin.model.vo.wiki;

import io.github.classgraph.utils.LogNode;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * ClassName: UpdateWikiCatalogReqVO
 * Package: com.terminal.admin.model.vo.wiki
 * Description:
 *
 * @Author: Smile
 * @Create: 25-12-18 21:02
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "更新知识库目录数据入�?VO")
public class UpdateWikiCatalogReqVO {

    /**
     * 知识库id
     */
    @NotNull(message = "id不能为空")
    private Long id;


    /**
     * 目录列表
     */
    @Valid
    private List<UpdateWikiCatalogItemReqVO> catalogs;
}
