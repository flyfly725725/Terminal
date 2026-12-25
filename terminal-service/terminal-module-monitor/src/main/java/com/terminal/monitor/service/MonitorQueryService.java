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
import com.terminal.monitor.model.result.MonitorVisitIpStatResult;
import com.terminal.monitor.model.result.MonitorVisitResult;

import java.util.List;

public interface MonitorQueryService {
    /**
     * 查询监控核心指标概览。
     *
     * @param query 查询条件
     * @return 监控概览查询结果
     */
    MonitorOverviewResult findOverview(MonitorQuery query);

    /**
     * 查询访问趋势和热门页面。
     *
     * @param query 查询条件
     * @return 访问流量查询结果
     */
    MonitorTrafficResult findTraffic(MonitorQuery query);

    /**
     * 查询 Web Vitals 汇总和慢页面。
     *
     * @param query 查询条件
     * @return 性能指标查询结果
     */
    MonitorPerformanceResult findPerformance(MonitorQuery query);

    /**
     * 分页查询前端错误日志。
     *
     * @param query 查询条件
     * @return 前端错误查询结果分页结果
     */
    PageResult<MonitorErrorResult> findErrorPage(MonitorQuery query);

    /**
     * 查询单条前端错误详情。
     *
     * @param query 查询条件
     * @return 前端错误查询结果
     */
    MonitorErrorResult findErrorDetail(MonitorQuery query);

    /**
     * 查询监控目标的可用性汇总。
     *
     * @param query 查询条件
     * @return 站点可用性查询结果列表
     */
    List<MonitorUptimeResult> findUptime(MonitorQuery query);

    /**
     * 查询可用性页面所需的汇总、趋势和故障数据。
     *
     * @param query 查询条件
     * @return 站点可用性页面数据
     */
    MonitorUptimeDashboardResult findUptimeDashboard(MonitorQuery query);

    /**
     * 分页查询用户访问明细。
     *
     * @param query 查询条件
     * @return 访问明细查询结果分页结果
     */
    PageResult<MonitorVisitResult> findVisitPage(MonitorQuery query);

    /**
     * 按具体日期和小时统计访问时段，供访问明细趋势图使用。
     *
     * @param query 查询条件
     * @return 逐小时访问统计结果列表
     */
    List<MonitorVisitHourlyResult> findVisitHourlyTrend(MonitorQuery query);

    /**
     * 按归属地统计筛选范围内的访问量。
     *
     * @param query 查询条件
     * @return 访问归属地统计结果列表
     */
    List<MonitorVisitLocationResult> findVisitLocationStats(MonitorQuery query);

    /**
     * 统计服务器当前自然日的访问日志条数。
     *
     * @param query 监控查询条件，提供应用和发布版本筛选
     * @return 今日访问总量
     */
    long findVisitTodayCount(MonitorQuery query);

    /**
     * 按访问次数降序分页查询服务器当日的访问 IP 统计。
     *
     * @param query 监控查询条件
     * @return 合并未知 IP 后的访问排行及分页信息
     */
    PageResult<MonitorVisitIpStatResult> findVisitIpStats(MonitorQuery query);
}
