package com.terminal.admin.model.vo.dashboard;

import io.swagger.annotations.ApiModel;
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
@ApiModel(value = "查询仪表盘文�?PV 访问量信息入�?VO")
public class FindDashboardPVStatisticsInfoRspVO {

    /**
     * 日期集合
     */
    private List<String> pvDates;

    /**
     * PV 浏览量集�?
     */
    private List<Long> pvCounts;
}
