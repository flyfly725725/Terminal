package com.terminal.admin.model.vo.wiki;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 更新知识库目录数据请求VO。
 *
 * @Author : Smile
 * @Create : 25-12-18 21:02
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "更新知识库目录数据请求VO")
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
