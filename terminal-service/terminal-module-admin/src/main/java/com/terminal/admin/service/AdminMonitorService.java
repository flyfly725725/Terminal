package com.terminal.admin.service;

import com.terminal.admin.model.vo.monitor.BanMonitorIpReqVO;
import com.terminal.admin.model.vo.monitor.FindMonitorDetailReqVO;
import com.terminal.admin.model.vo.monitor.FindMonitorIpBlacklistReqVO;
import com.terminal.admin.model.vo.monitor.FindMonitorReqVO;
import com.terminal.admin.model.vo.monitor.UnbanMonitorIpReqVO;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.monitor.model.result.MonitorIpBlacklistResult;

public interface AdminMonitorService {
    /**
     * 查询后台监控概览。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    Result findMonitorOverview(FindMonitorReqVO reqVO);

    /**
     * 查询后台流量分析数据。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    Result findMonitorTraffic(FindMonitorReqVO reqVO);

    /**
     * 查询后台性能指标数据。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    Result findMonitorPerformance(FindMonitorReqVO reqVO);

    /**
     * 分页查询后台错误日志。
     *
     * @param reqVO 监控查询请求
     * @return 分页查询响应参数工具类
     */
    PageResult findMonitorErrorPage(FindMonitorReqVO reqVO);

    /**
     * 查询后台错误日志详情。
     *
     * @param reqVO 监控详情查询请求
     * @return 响应参数工具类
     */
    Result findMonitorErrorDetail(FindMonitorDetailReqVO reqVO);

    /**
     * 查询站点可用性。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    Result findMonitorUptime(FindMonitorReqVO reqVO);

    /**
     * 查询可用性页面的图表与故障数据。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    Result findMonitorUptimeDashboard(FindMonitorReqVO reqVO);

    /**
     * 分页查询用户访问明细。
     *
     * @param reqVO 监控查询请求
     * @return 分页查询响应参数工具类
     */
    PageResult findMonitorVisitPage(FindMonitorReqVO reqVO);

    /**
     * 查询访问明细页面的逐小时访问趋势。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    Result findMonitorVisitHourlyTrend(FindMonitorReqVO reqVO);

    /**
     * 查询用户访问归属地统计。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    Result findMonitorVisitLocationStats(FindMonitorReqVO reqVO);

    /**
     * 查询当前应用在服务器今日的访问总量。
     *
     * @param reqVO 监控查询请求
     * @return 包含今日访问总量的响应参数工具类
     */
    Result findMonitorVisitTodayCount(FindMonitorReqVO reqVO);

    /**
     * 分页查询服务器当日的访问 IP 排行及归属地。
     *
     * @param reqVO 监控查询请求
     * @return 按访问次数降序排列的当日 IP 统计分页结果
     */
    PageResult findMonitorVisitIpStats(FindMonitorReqVO reqVO);

    /**
     * 封禁指定 IP，保留管理员操作信息。
     *
     * @param reqVO IP 封禁请求
     * @param currentRequestIp 当前请求 IP
     * @return 封禁结果
     */
    Result<Void> banMonitorIp(BanMonitorIpReqVO reqVO, String currentRequestIp);

    /**
     * 解除指定记录或 IP 的封禁。
     *
     * @param reqVO IP 解封请求
     * @return 解封结果
     */
    Result<Void> unbanMonitorIp(UnbanMonitorIpReqVO reqVO);

    /**
     * 按筛选条件分页查询 IP 黑名单。
     *
     * @param reqVO IP 黑名单分页请求
     * @return 黑名单分页结果
     */
    PageResult<MonitorIpBlacklistResult> findMonitorIpBlacklistPage(FindMonitorIpBlacklistReqVO reqVO);
}
