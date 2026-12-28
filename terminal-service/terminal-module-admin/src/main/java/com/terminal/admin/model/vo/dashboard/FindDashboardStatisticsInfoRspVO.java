package com.terminal.admin.model.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClassName: FindDashboardStatisticsInfoRspVO
 * Package: com.terminal.weblog.admin.model.vo.dashboard
 * Description:
 *
 * @Author: Smile
 * @Create: 25-8-26 22:41
 * @Version 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "查询仪表盘基础统计信息入参 VO")
public class FindDashboardStatisticsInfoRspVO {

    /**
     * 文章总数
     */
    private Long articleTotalCount;

    /**
     * 分类总数
     */
    private Long categoryTotalCount;

    /**
     * 标签总数
     */
    private Long tagTotalCount;

    /**
     * 总浏览量
     */
    private Long pvTotalCount;


}
