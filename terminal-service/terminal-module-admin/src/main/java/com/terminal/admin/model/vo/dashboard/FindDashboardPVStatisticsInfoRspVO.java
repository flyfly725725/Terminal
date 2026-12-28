package com.terminal.admin.model.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * ClassName: FindDashboardPVStatisticsInfoRspVO
 * Package: com.terminal.weblog.admin.model.vo.dashboard
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-1 21:32
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "查询仪表盘文章量信息响应VO")
public class FindDashboardPVStatisticsInfoRspVO {

    /**
     * 日期集合
     */
    private List<String> pvDates;

    /**
     * PV 浏览量集合
     */
    private List<Long> pvCounts;
}
