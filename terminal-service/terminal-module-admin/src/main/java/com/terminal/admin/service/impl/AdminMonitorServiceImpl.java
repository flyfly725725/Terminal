package com.terminal.admin.service.impl;

import com.terminal.admin.model.vo.monitor.BanMonitorIpReqVO;
import com.terminal.admin.model.vo.monitor.FindMonitorDetailReqVO;
import com.terminal.admin.model.vo.monitor.FindMonitorIpBlacklistReqVO;
import com.terminal.admin.model.vo.monitor.FindMonitorReqVO;
import com.terminal.admin.model.vo.monitor.UnbanMonitorIpReqVO;
import com.terminal.admin.service.AdminMonitorService;
import com.terminal.admin.utils.PermissionUtil;
import com.terminal.common.domain.entity.SysUserDO;
import com.terminal.common.domain.mapper.SysUserMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.monitor.model.query.MonitorQuery;
import com.terminal.monitor.model.result.MonitorIpBlacklistResult;
import com.terminal.monitor.model.result.MonitorVisitIpStatResult;
import com.terminal.monitor.model.result.MonitorVisitResult;
import com.terminal.monitor.service.IpLocationService;
import com.terminal.monitor.service.MonitorIpBlacklistService;
import com.terminal.monitor.service.MonitorQueryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AdminMonitorServiceImpl implements AdminMonitorService {

    private final MonitorQueryService monitorQueryService;
    private final IpLocationService ipLocationService;
    // 全站 IP 封禁和管理员身份
    private final MonitorIpBlacklistService ipBlacklistService;
    private final SysUserMapper sysUserMapper;
    private final PermissionUtil permissionUtil;

    public AdminMonitorServiceImpl(MonitorQueryService monitorQueryService, IpLocationService ipLocationService,
            MonitorIpBlacklistService ipBlacklistService, SysUserMapper sysUserMapper, PermissionUtil permissionUtil) {
        this.monitorQueryService = monitorQueryService;
        this.ipLocationService = ipLocationService;
        this.ipBlacklistService = ipBlacklistService;
        this.sysUserMapper = sysUserMapper;
        this.permissionUtil = permissionUtil;
    }

    /**
     * 查询并包装监控概览数据。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    @Override
    public Result findMonitorOverview(FindMonitorReqVO reqVO) {
        return Result.success(monitorQueryService.findOverview(toQuery(reqVO)));
    }

    /**
     * 查询并包装流量分析数据。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    @Override
    public Result findMonitorTraffic(FindMonitorReqVO reqVO) {
        return Result.success(monitorQueryService.findTraffic(toQuery(reqVO)));
    }

    /**
     * 查询并包装性能指标数据。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    @Override
    public Result findMonitorPerformance(FindMonitorReqVO reqVO) {
        return Result.success(monitorQueryService.findPerformance(toQuery(reqVO)));
    }

    /**
     * 分页查询错误日志。
     *
     * @param reqVO 监控查询请求
     * @return 分页查询响应参数工具类
     */
    @Override
    public PageResult findMonitorErrorPage(FindMonitorReqVO reqVO) {
        return monitorQueryService.findErrorPage(toQuery(reqVO));
    }

    /**
     * 查询指定错误日志详情。
     *
     * @param reqVO 监控详情查询请求
     * @return 响应参数工具类
     */
    @Override
    public Result findMonitorErrorDetail(FindMonitorDetailReqVO reqVO) {
        return Result.success(monitorQueryService.findErrorDetail(MonitorQuery.builder().id(reqVO.getId()).build()));
    }

    /**
     * 查询站点可用性汇总。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    @Override
    public Result findMonitorUptime(FindMonitorReqVO reqVO) {
        return Result.success(monitorQueryService.findUptime(toQuery(reqVO)));
    }

    /**
     * 查询并包装可用性页面的图表与故障数据。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    @Override
    public Result findMonitorUptimeDashboard(FindMonitorReqVO reqVO) {
        return Result.success(monitorQueryService.findUptimeDashboard(toQuery(reqVO)));
    }

    /**
     * 分页查询访问明细并返回完整客户端 IP。
     *
     * @param reqVO 监控查询请求
     * @return 访问明细查询结果分页结果
     */
    @Override
    public PageResult<MonitorVisitResult> findMonitorVisitPage(FindMonitorReqVO reqVO) {
        PageResult<MonitorVisitResult> page = monitorQueryService.findVisitPage(toQuery(reqVO));
        Set<String> ips = page.getData().stream().map(MonitorVisitResult::getIpAddress).collect(Collectors.toSet());
        Set<String> bannedIps = ipBlacklistService.findBannedIps(ips);
        Map<String, String> resolvedLocations = new HashMap<>();
        page.getData().forEach(visit -> {
            String ipAddress = visit.getIpAddress();
            visit.setIsBanned(ipAddress != null && bannedIps.contains(ipAddress));
            visit.setBrowserType(browserType(visit.getUserAgent()));
            if (!isChineseLocation(visit.getLocation())) {
                visit.setLocation(ipAddress == null ? "未知" : resolvedLocations.computeIfAbsent(ipAddress,
                        ipLocationService::resolve));
            }
        });
        return page;
    }

    /**
     * 查询访问明细页独立的逐小时访问趋势。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    @Override
    public Result findMonitorVisitHourlyTrend(FindMonitorReqVO reqVO) {
        return Result.success(monitorQueryService.findVisitHourlyTrend(toQuery(reqVO)));
    }

    /**
     * 识别常见桌面及移动浏览器，优先识别内置浏览器标识。
     *
     * @param userAgent 客户端User-Agent
     * @return 客户端浏览器名称
     */
    private String browserType(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) {
            return "未知";
        }
        String agent = userAgent.toLowerCase(Locale.ROOT);
        if (agent.contains("micromessenger")) return "微信内置浏览器";
        if (agent.contains("edg/") || agent.contains("edgios/") || agent.contains("edga/")) return "Edge";
        if (agent.contains("opr/") || agent.contains("opera")) return "Opera";
        if (agent.contains("samsungbrowser/")) return "三星浏览器";
        if (agent.contains("firefox/") || agent.contains("fxios/")) return "Firefox";
        if (agent.contains("chrome/") || agent.contains("crios/")) return "Chrome";
        if (agent.contains("safari/")) return "Safari";
        return "其他";
    }

    /**
     * 识别已保存的中文归属地，英文历史值需要重新解析。
     *
     * @param location IP归属地文本
     * @return 归属地是否已包含中文描述
     */
    private boolean isChineseLocation(String location) {
        return location != null && location.codePoints().anyMatch(codePoint ->
                Character.UnicodeScript.of(codePoint) == Character.UnicodeScript.HAN)
                && location.codePoints().noneMatch(codePoint ->
                Character.UnicodeScript.of(codePoint) == Character.UnicodeScript.LATIN);
    }

    /**
     * 查询筛选范围内的访问归属地统计。
     *
     * @param reqVO 监控查询请求
     * @return 响应参数工具类
     */
    @Override
    public Result findMonitorVisitLocationStats(FindMonitorReqVO reqVO) {
        return Result.success(monitorQueryService.findVisitLocationStats(toQuery(reqVO)));
    }

    /**
     * 为访问明细页提供独立于所选时段的今日访问总量。
     *
     * @param reqVO 监控查询请求
     * @return 包含今日访问总量的响应参数工具类
     */
    @Override
    public Result findMonitorVisitTodayCount(FindMonitorReqVO reqVO) {
        return Result.success(monitorQueryService.findVisitTodayCount(toQuery(reqVO)));
    }

    /**
     * 分页返回服务器当日的访问 IP 排行，并将当前页的英文归属地补全为中文。
     *
     * @param reqVO 监控查询请求
     * @return 包含中文归属地的当日访问 IP 统计分页结果
     */
    @Override
    public PageResult<MonitorVisitIpStatResult> findMonitorVisitIpStats(FindMonitorReqVO reqVO) {
        PageResult<MonitorVisitIpStatResult> page = monitorQueryService.findVisitIpStats(toQuery(reqVO));
        Set<String> ips = page.getData().stream()
                .map(MonitorVisitIpStatResult::getIpAddress).collect(Collectors.toSet());
        Set<String> bannedIps = ipBlacklistService.findBannedIps(ips);
        page.getData().forEach(stat -> {
            String ipAddress = stat.getIpAddress();
            stat.setIsBanned(ipAddress != null && bannedIps.contains(ipAddress));
            if (ipAddress == null || ipAddress.isBlank() || "未知".equals(ipAddress)) {
                stat.setLocation("未知");
            } else if (!isChineseLocation(stat.getLocation())) {
                stat.setLocation(ipLocationService.resolve(ipAddress));
            }
        });
        return page;
    }

    /**
     * 封禁指定 IP，保留管理员操作信息。
     *
     * @param reqVO IP 封禁请求
     * @param currentRequestIp 当前请求 IP
     * @return 封禁结果
     */
    @Override
    public Result<Void> banMonitorIp(BanMonitorIpReqVO reqVO, String currentRequestIp) {
        String operatorUuid = permissionUtil.getCurrentUserId();
        SysUserDO operator = sysUserMapper.selectById(operatorUuid);
        String operatorName = operatorUuid;
        if (operator != null) {
            operatorName = StringUtils.hasText(operator.getNickName())
                    ? operator.getNickName() : operator.getUserName();
        }
        ipBlacklistService.banIp(reqVO.getIpAddress(), reqVO.getDurationMinutes(), reqVO.getReason(),
                operatorUuid, StringUtils.hasText(operatorName) ? operatorName : operatorUuid, currentRequestIp);
        return Result.success();
    }

    /**
     * 解除指定记录或 IP 的封禁。
     *
     * @param reqVO IP 解封请求
     * @return 解封结果
     */
    @Override
    public Result<Void> unbanMonitorIp(UnbanMonitorIpReqVO reqVO) {
        ipBlacklistService.unbanIp(reqVO.getId(), reqVO.getIpAddress());
        return Result.success();
    }

    /**
     * 按筛选条件分页查询 IP 黑名单。
     *
     * @param reqVO IP 黑名单分页请求
     * @return 黑名单分页结果
     */
    @Override
    public PageResult<MonitorIpBlacklistResult> findMonitorIpBlacklistPage(FindMonitorIpBlacklistReqVO reqVO) {
        return ipBlacklistService.findBlacklistPage(reqVO.getIpAddress(), reqVO.getStatus(),
                reqVO.getCurrent(), reqVO.getSize());
    }

    /**
     * 统一监控查询时间、分页边界和筛选条件。
     *
     * @param reqVO 监控查询请求
     * @return 统一监控查询时间、分页边界和筛选条件
     */
    private MonitorQuery toQuery(FindMonitorReqVO reqVO) {
        LocalDateTime endTime = reqVO.getEndTime() == null ? LocalDateTime.now() : reqVO.getEndTime();
        LocalDateTime startTime = reqVO.getStartTime() == null
                ? endTime.toLocalDate().atStartOfDay() : reqVO.getStartTime();
        if (startTime.isAfter(endTime) || Duration.between(startTime, endTime).toDays() > 90) {
            throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
        }
        long current = reqVO.getCurrent() == null ? 1 : Math.max(1, reqVO.getCurrent());
        long size = reqVO.getSize() == null ? 10 : Math.max(1, Math.min(100, reqVO.getSize()));
        return MonitorQuery.builder().appCode(reqVO.getAppCode()).releaseVersion(reqVO.getReleaseVersion())
                .startTime(startTime).endTime(endTime)
                .errorType(reqVO.getErrorType()).keyword(reqVO.getKeyword()).current(current).size(size).build();
    }

}
