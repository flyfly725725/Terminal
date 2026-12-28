package com.terminal.admin.controller.admin;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.terminal.admin.model.vo.monitor.BanMonitorIpReqVO;
import com.terminal.admin.model.vo.monitor.FindMonitorDetailReqVO;
import com.terminal.admin.model.vo.monitor.FindMonitorIpBlacklistReqVO;
import com.terminal.admin.model.vo.monitor.FindMonitorReqVO;
import com.terminal.admin.model.vo.monitor.UnbanMonitorIpReqVO;
import com.terminal.admin.service.AdminMonitorService;
import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.utils.IpUtil;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.monitor.model.result.MonitorIpBlacklistResult;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/admin/monitor")
@Tag(name = "Admin 系统监控")
@SaCheckRole("ADMIN")
public class AdminMonitorController {

    private final AdminMonitorService adminMonitorService;

    // 当前请求用于识别管理员自己的 IP。
    @Resource
    private HttpServletRequest request;

    public AdminMonitorController(AdminMonitorService adminMonitorService) {
        this.adminMonitorService = adminMonitorService;
    }

    /**
     * 提供监控核心指标概览接口。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    @PostMapping("/overview")
    @Operation(summary = "获取监控概览")
    @ApiOperationLog(description = "获取监控概览")
    public Result overview(@RequestBody @Validated FindMonitorReqVO reqVO) {
        return adminMonitorService.findMonitorOverview(reqVO);
    }

    /**
     * 提供访问趋势和热门页面接口。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    @PostMapping("/traffic")
    @Operation(summary = "获取监控流量数据")
    @ApiOperationLog(description = "获取监控流量数据")
    public Result traffic(@RequestBody @Validated FindMonitorReqVO reqVO) {
        return adminMonitorService.findMonitorTraffic(reqVO);
    }

    /**
     * 提供 Web Vitals 和慢页面接口。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    @PostMapping("/performance")
    @Operation(summary = "获取监控性能数据")
    @ApiOperationLog(description = "获取监控性能数据")
    public Result performance(@RequestBody @Validated FindMonitorReqVO reqVO) {
        return adminMonitorService.findMonitorPerformance(reqVO);
    }

    /**
     * 提供前端错误日志分页接口。
     *
     * @param reqVO 监控查询请求
     * @return 分页查询响应参数工具类
     */
    @PostMapping("/error/page/list")
    @Operation(summary = "获取监控错误分页")
    @ApiOperationLog(description = "获取监控错误分页")
    public PageResult errorPage(@RequestBody @Validated FindMonitorReqVO reqVO) {
        return adminMonitorService.findMonitorErrorPage(reqVO);
    }

    /**
     * 提供前端错误日志详情接口。
     *
     * @param reqVO 监控详情查询请求
     * @return 响应参数工具类
     */
    @PostMapping("/error/detail")
    @Operation(summary = "获取监控错误详情")
    @ApiOperationLog(description = "获取监控错误详情")
    public Result errorDetail(@RequestBody @Validated FindMonitorDetailReqVO reqVO) {
        return adminMonitorService.findMonitorErrorDetail(reqVO);
    }

    /**
     * 提供站点可用性查询接口。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    @PostMapping("/uptime")
    @Operation(summary = "获取站点可用性")
    @ApiOperationLog(description = "获取站点可用性")
    public Result uptime(@RequestBody @Validated FindMonitorReqVO reqVO) {
        return adminMonitorService.findMonitorUptime(reqVO);
    }

    /**
     * 提供可用性页面图表与故障数据接口。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    @PostMapping("/uptime/dashboard")
    @Operation(summary = "获取可用性页面数据")
    @ApiOperationLog(description = "获取可用性页面数据")
    public Result uptimeDashboard(@RequestBody @Validated FindMonitorReqVO reqVO) {
        return adminMonitorService.findMonitorUptimeDashboard(reqVO);
    }

    /**
     * 提供用户访问明细分页接口。
     *
     * @param reqVO 监控查询请求
     * @return 分页查询响应参数工具类
     */
    @PostMapping("/visit/page/list")
    @Operation(summary = "获取访问明细分页")
    @ApiOperationLog(description = "获取访问明细分页")
    public PageResult visitPage(@RequestBody @Validated FindMonitorReqVO reqVO) {
        return adminMonitorService.findMonitorVisitPage(reqVO);
    }

    /**
     * 提供访问明细页面的逐小时趋势接口。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    @PostMapping("/visit/hourly/trend")
    @Operation(summary = "获取逐小时访问趋势")
    @ApiOperationLog(description = "获取逐小时访问趋势")
    public Result visitHourlyTrend(@RequestBody @Validated FindMonitorReqVO reqVO) {
        return adminMonitorService.findMonitorVisitHourlyTrend(reqVO);
    }

    /**
     * 提供访问归属地统计接口。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    @PostMapping("/visit/location/stats")
    @Operation(summary = "获取访问归属地统计")
    @ApiOperationLog(description = "获取访问归属地统计")
    public Result visitLocationStats(@RequestBody @Validated FindMonitorReqVO reqVO) {
        return adminMonitorService.findMonitorVisitLocationStats(reqVO);
    }

    /**
     * 为访问明细页提供服务器今日的访问总量。
     *
     * @param reqVO 监控查询请求
     * @return 包含今日访问总量的响应参数工具类
     */
    @PostMapping("/visit/today/count")
    @Operation(summary = "获取今日总访问量")
    @ApiOperationLog(description = "获取今日总访问量")
    public Result visitTodayCount(@RequestBody @Validated FindMonitorReqVO reqVO) {
        return adminMonitorService.findMonitorVisitTodayCount(reqVO);
    }

    /**
     * 按访问次数降序分页返回服务器当日的 IP 统计及归属地。
     *
     * @param reqVO 监控查询请求
     * @return 当日访问 IP 排行及分页信息
     */
    @PostMapping("/visit/ip/stats")
    @Operation(summary = "分页获取服务器当日访问 IP 统计")
    @ApiOperationLog(description = "分页获取服务器当日访问 IP 统计")
    public PageResult visitIpStats(@RequestBody @Validated FindMonitorReqVO reqVO) {
        return adminMonitorService.findMonitorVisitIpStats(reqVO);
    }

    /**
     * 封禁指定 IP，保留管理员操作信息。
     *
     * @param reqVO IP 封禁请求
     * @return 封禁结果
     */
    @PostMapping("/ip/ban")
    @Operation(summary = "封禁 IP")
    @ApiOperationLog(description = "封禁 IP")
    public Result<Void> banMonitorIp(@RequestBody @Validated BanMonitorIpReqVO reqVO) {
        return adminMonitorService.banMonitorIp(reqVO, IpUtil.getIpAddressOrUnknown(request));
    }

    /**
     * 解除指定记录或 IP 的封禁。
     *
     * @param reqVO IP 解封请求
     * @return 解封结果
     */
    @PostMapping("/ip/unban")
    @Operation(summary = "解封 IP")
    @ApiOperationLog(description = "解封 IP")
    public Result<Void> unbanMonitorIp(@RequestBody @Validated UnbanMonitorIpReqVO reqVO) {
        return adminMonitorService.unbanMonitorIp(reqVO);
    }

    /**
     * 按筛选条件分页查询 IP 黑名单。
     *
     * @param reqVO IP 黑名单分页请求
     * @return 黑名单分页结果
     */
    @PostMapping("/ip/blacklist/page/list")
    @Operation(summary = "查询 IP 黑名单")
    @ApiOperationLog(description = "查询 IP 黑名单")
    public PageResult<MonitorIpBlacklistResult> findMonitorIpBlacklistPage(
            @RequestBody @Validated FindMonitorIpBlacklistReqVO reqVO) {
        return adminMonitorService.findMonitorIpBlacklistPage(reqVO);
    }
}
