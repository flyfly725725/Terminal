package com.terminal.admin.model.vo.wiki;

import com.terminal.common.model.BasePageQuery;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * ClassName: FindWikiPageListReqVO
 * Package: com.terminal.admin.model.vo.wiki
 * Description:
 *
 * @Author: Smile
 * @Create: 25-12-16 14:32
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "查询知识库分页列表VO")
public class FindWikiPageListReqVO extends BasePageQuery {

    /**
     * 知识库标�?
     */
    private String title;

    /**
     * 发布的起始日�?
     */
    private LocalDate startDate;

    /**
     * 发布的结束日�?
     */
    private LocalDate endDate;

}
