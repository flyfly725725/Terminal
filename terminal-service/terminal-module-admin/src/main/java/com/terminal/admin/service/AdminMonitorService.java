package com.terminal.admin.service;

import com.terminal.admin.model.vo.monitor.FindMonitorDetailReqVO;
import com.terminal.admin.model.vo.monitor.FindMonitorReqVO;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;

public interface AdminMonitorService {
    /**
     * 查询后台监控概览。
     */
    Result findMonitorOverview(FindMonitorReqVO reqVO);

    /**
     * 查询后台流量分析数据。
     */
    Result findMonitorTraffic(FindMonitorReqVO reqVO);

    /**
     * 查询后台性能指标数据。
     */
    Result findMonitorPerformance(FindMonitorReqVO reqVO);

    /**
     * 分页查询后台错误日志。
     */
    PageResult findMonitorErrorPage(FindMonitorReqVO reqVO);

    /**
     * 查询后台错误日志详情。
     */
    Result findMonitorErrorDetail(FindMonitorDetailReqVO reqVO);

    /**
     * 查询站点可用性。
     */
    Result findMonitorUptime(FindMonitorReqVO reqVO);

    /**
     * 查询可用性页面的图表与故障数据。
     */
    Result findMonitorUptimeDashboard(FindMonitorReqVO reqVO);

    /**
     * 分页查询用户访问明细。
     */
    PageResult findMonitorVisitPage(FindMonitorReqVO reqVO);

    /**
     * 查询访问明细页面的逐小时访问趋势。
     */
    Result findMonitorVisitHourlyTrend(FindMonitorReqVO reqVO);

    /**
     * 查询用户访问归属地统计。
     */
    Result findMonitorVisitLocationStats(FindMonitorReqVO reqVO);
}
