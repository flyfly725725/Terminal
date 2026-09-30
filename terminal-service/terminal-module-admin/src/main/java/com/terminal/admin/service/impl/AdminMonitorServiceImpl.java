package com.terminal.admin.service.impl;

import com.terminal.admin.model.vo.monitor.FindMonitorDetailReqVO;
import com.terminal.admin.model.vo.monitor.FindMonitorReqVO;
import com.terminal.admin.service.AdminMonitorService;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.monitor.model.query.MonitorQuery;
import com.terminal.monitor.service.MonitorQueryService;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class AdminMonitorServiceImpl implements AdminMonitorService {

    private final MonitorQueryService monitorQueryService;

    public AdminMonitorServiceImpl(MonitorQueryService monitorQueryService) {
        this.monitorQueryService = monitorQueryService;
    }

    /**
     * 查询并包装监控概览数据。
     */
    @Override
    public Result findMonitorOverview(FindMonitorReqVO reqVO) {
        return Result.success(monitorQueryService.findOverview(toQuery(reqVO)));
    }

    /**
     * 查询并包装流量分析数据。
     */
    @Override
    public Result findMonitorTraffic(FindMonitorReqVO reqVO) {
        return Result.success(monitorQueryService.findTraffic(toQuery(reqVO)));
    }

    /**
     * 查询并包装性能指标数据。
     */
    @Override
    public Result findMonitorPerformance(FindMonitorReqVO reqVO) {
        return Result.success(monitorQueryService.findPerformance(toQuery(reqVO)));
    }

    /**
     * 分页查询错误日志。
     */
    @Override
    public PageResult findMonitorErrorPage(FindMonitorReqVO reqVO) {
        return monitorQueryService.findErrorPage(toQuery(reqVO));
    }

    /**
     * 查询指定错误日志详情。
     */
    @Override
    public Result findMonitorErrorDetail(FindMonitorDetailReqVO reqVO) {
        return Result.success(monitorQueryService.findErrorDetail(MonitorQuery.builder().id(reqVO.getId()).build()));
    }

    /**
     * 查询站点可用性汇总。
     */
    @Override
    public Result findMonitorUptime(FindMonitorReqVO reqVO) {
        return Result.success(monitorQueryService.findUptime(toQuery(reqVO)));
    }

    /**
     * 查询并包装可用性页面的图表与故障数据。
     */
    @Override
    public Result findMonitorUptimeDashboard(FindMonitorReqVO reqVO) {
        return Result.success(monitorQueryService.findUptimeDashboard(toQuery(reqVO)));
    }

    /**
     * 分页查询访问明细并返回完整客户端 IP。
     */
    @Override
    public PageResult findMonitorVisitPage(FindMonitorReqVO reqVO) {
        return monitorQueryService.findVisitPage(toQuery(reqVO));
    }

    /**
     * 查询筛选范围内的访问归属地统计。
     */
    @Override
    public Result findMonitorVisitLocationStats(FindMonitorReqVO reqVO) {
        return Result.success(monitorQueryService.findVisitLocationStats(toQuery(reqVO)));
    }

    /**
     * 统一监控查询时间、分页边界和筛选条件。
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
