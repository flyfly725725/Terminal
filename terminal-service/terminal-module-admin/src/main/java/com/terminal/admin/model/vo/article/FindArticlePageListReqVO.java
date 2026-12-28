package com.terminal.admin.model.vo.article;

import com.terminal.common.model.BasePageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;

/**
 * 查询文章分页数据入参 VO
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "查询文章分页数据入参 VO")
public class FindArticlePageListReqVO extends BasePageQuery {


    /**
     * 文章标题
     */
    private String title;

    /**
     * 发布的起始日期
     */
    private LocalDate startDate;

    /**
     * 发布的结束日期
     */
    private LocalDate endDate;

    /**
     * 文章类型
     */
    private Integer type;

    /**
     * 是否发布
     */
    private Integer status;

    /**
     * 文章来源筛选：1原创，2转载；为空时查询全部。
     */
    @Min(value = 1, message = "文章来源类型只能为原创或转载")
    @Max(value = 2, message = "文章来源类型只能为原创或转载")
    private Integer sourceType;
}
