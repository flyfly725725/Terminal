package com.terminal.monitor.service;

import com.terminal.common.utils.PageResult;
import com.terminal.monitor.model.query.MonitorQuery;
import com.terminal.monitor.model.result.MonitorErrorResult;
import com.terminal.monitor.model.result.MonitorOverviewResult;
import com.terminal.monitor.model.result.MonitorPerformanceResult;
import com.terminal.monitor.model.result.MonitorTrafficResult;
import com.terminal.monitor.model.result.MonitorUptimeDashboardResult;
import com.terminal.monitor.model.result.MonitorUptimeResult;
import com.terminal.monitor.model.result.MonitorVisitLocationResult;
import com.terminal.monitor.model.result.MonitorVisitHourlyResult;
import com.terminal.monitor.model.result.MonitorVisitResult;

import java.util.List;

public interface MonitorQueryService {
    /**
     * 查询监控核心指标概览。
     */
    MonitorOverviewResult findOverview(MonitorQuery query);

    /**
     * 查询访问趋势和热门页面。
     */
    MonitorTrafficResult findTraffic(MonitorQuery query);

    /**
     * 查询 Web Vitals 汇总和慢页面。
     */
    MonitorPerformanceResult findPerformance(MonitorQuery query);

    /**
     * 分页查询前端错误日志。
     */
    PageResult<MonitorErrorResult> findErrorPage(MonitorQuery query);

    /**
     * 查询单条前端错误详情。
     */
    MonitorErrorResult findErrorDetail(MonitorQuery query);

    /**
     * 查询监控目标的可用性汇总。
     */
    List<MonitorUptimeResult> findUptime(MonitorQuery query);

    /**
     * 查询可用性页面所需的汇总、趋势和故障数据。
     */
    MonitorUptimeDashboardResult findUptimeDashboard(MonitorQuery query);

    /**
     * 分页查询用户访问明细。
     */
    PageResult<MonitorVisitResult> findVisitPage(MonitorQuery query);

    /**
     * 按具体日期和小时统计访问时段，供访问明细趋势图使用。
     */
    List<MonitorVisitHourlyResult> findVisitHourlyTrend(MonitorQuery query);

    /**
     * 按归属地统计筛选范围内的访问量。
     */
    List<MonitorVisitLocationResult> findVisitLocationStats(MonitorQuery query);
}
