package com.terminal.monitor.model.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 访问流量查询结果。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorTrafficResult {
    private List<MonitorDailyTrendResult> trends;
    private List<MonitorRouteResult> topRoutes;
    private List<MonitorHourlyTrafficResult> hourlyVisits;
}
