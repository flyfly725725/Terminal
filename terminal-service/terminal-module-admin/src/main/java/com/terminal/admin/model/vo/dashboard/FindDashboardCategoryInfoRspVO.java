package com.terminal.admin.model.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author smile
 * @create 26-4-24 15:31
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "查询仪表盘分类数量响应VO")
public class FindDashboardCategoryInfoRspVO {

    private String name;

    private Long value;

}
