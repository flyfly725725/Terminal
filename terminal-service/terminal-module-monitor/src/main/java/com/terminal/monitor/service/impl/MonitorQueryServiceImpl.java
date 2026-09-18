package com.terminal.monitor.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.terminal.common.domain.entity.MonitorDailyStatDO;
import com.terminal.common.domain.entity.MonitorErrorDO;
import com.terminal.common.domain.entity.MonitorHeartbeatDO;
import com.terminal.common.domain.entity.MonitorRouteDailyStatDO;
import com.terminal.common.domain.entity.MonitorUserVisitLogDO;
import com.terminal.common.domain.entity.MonitorWebVitalDO;
import com.terminal.common.domain.mapper.MonitorDailyStatMapper;
import com.terminal.common.domain.mapper.MonitorErrorMapper;
import com.terminal.common.domain.mapper.MonitorHeartbeatMapper;
import com.terminal.common.domain.mapper.MonitorRouteDailyStatMapper;
import com.terminal.common.domain.mapper.MonitorUserVisitLogMapper;
import com.terminal.common.domain.mapper.MonitorWebVitalMapper;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.PageResult;
import com.terminal.monitor.config.MonitorProperties;
import com.terminal.monitor.model.query.MonitorQuery;
import com.terminal.monitor.model.result.MonitorDailyTrendResult;
import com.terminal.monitor.model.result.MonitorErrorResult;
import com.terminal.monitor.model.result.MonitorOverviewResult;
import com.terminal.monitor.model.result.MonitorPerformanceResult;
import com.terminal.monitor.model.result.MonitorRouteResult;
import com.terminal.monitor.model.result.MonitorTrafficResult;
import com.terminal.monitor.model.result.MonitorUptimeResult;
import com.terminal.monitor.model.result.MonitorVisitResult;
import com.terminal.monitor.service.MonitorQueryService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MonitorQueryServiceImpl implements MonitorQueryService {

    private final MonitorProperties properties;
    private final MonitorDailyStatMapper dailyStatMapper;
    private final MonitorRouteDailyStatMapper routeStatMapper;
    private final MonitorErrorMapper errorMapper;
    private final MonitorUserVisitLogMapper visitMapper;
    private final MonitorWebVitalMapper vitalMapper;
    private final MonitorHeartbeatMapper heartbeatMapper;

    public MonitorQueryServiceImpl(MonitorProperties properties, MonitorDailyStatMapper dailyStatMapper,
                                   MonitorRouteDailyStatMapper routeStatMapper, MonitorErrorMapper errorMapper,
                                   MonitorUserVisitLogMapper visitMapper, MonitorWebVitalMapper vitalMapper,
                                   MonitorHeartbeatMapper heartbeatMapper) {
        this.properties = properties;
        this.dailyStatMapper = dailyStatMapper;
        this.routeStatMapper = routeStatMapper;
        this.errorMapper = errorMapper;
        this.visitMapper = visitMapper;
        this.vitalMapper = vitalMapper;
        this.heartbeatMapper = heartbeatMapper;
    }

    /**
     * 查询核心访问、错误、性能和可用性指标。
     */
    @Override
    public MonitorOverviewResult findOverview(MonitorQuery query) {
        if (!properties.isEnabled()) {
            return MonitorOverviewResult.builder().pvCount(0L).uvCount(0L).sessionCount(0L).loginUserCount(0L)
                    .errorCount(0L).errorRate(BigDecimal.ZERO).uptimeRate(BigDecimal.ZERO).build();
        }
        if (isTodayQuery(query)) {
            return findTodayOverview(query);
        }
        List<MonitorDailyStatDO> stats = dailyStatMapper.selectList(dailyWrapper(query));
        long pv = sum(stats, MonitorDailyStatDO::getPvCount);
        long errors = sum(stats, MonitorDailyStatDO::getErrorCount);
        List<MonitorHeartbeatDO> heartbeats = heartbeatMapper.selectList(heartbeatWrapper(query));
        return MonitorOverviewResult.builder().pvCount(pv).uvCount(sum(stats, MonitorDailyStatDO::getUvCount))
                .sessionCount(sum(stats, MonitorDailyStatDO::getSessionCount))
                .loginUserCount(sum(stats, MonitorDailyStatDO::getLoginUserCount)).errorCount(errors)
                .errorRate(rate(errors, pv)).lcpP75(max(stats, MonitorDailyStatDO::getLcpP75))
                .inpP75(max(stats, MonitorDailyStatDO::getInpP75)).clsP75(max(stats, MonitorDailyStatDO::getClsP75))
                .uptimeRate(uptimeRate(heartbeats)).build();
    }

    /**
     * 查询按日访问趋势和热门页面排行。
     */
    @Override
    public MonitorTrafficResult findTraffic(MonitorQuery query) {
        if (!properties.isEnabled()) {
            return MonitorTrafficResult.builder().trends(new ArrayList<>()).topRoutes(new ArrayList<>()).build();
        }
        if (isTodayQuery(query)) {
            return findTodayTraffic(query);
        }
        List<MonitorDailyTrendResult> trends = dailyStatMapper.selectList(dailyWrapper(query)).stream()
                .collect(Collectors.groupingBy(MonitorDailyStatDO::getStatDate, LinkedHashMap::new,
                        Collectors.toList()))
                .entrySet().stream().map(entry -> MonitorDailyTrendResult.builder().date(entry.getKey())
                        .pvCount(sum(entry.getValue(), MonitorDailyStatDO::getPvCount))
                        .uvCount(sum(entry.getValue(), MonitorDailyStatDO::getUvCount))
                        .sessionCount(sum(entry.getValue(), MonitorDailyStatDO::getSessionCount))
                        .errorCount(sum(entry.getValue(), MonitorDailyStatDO::getErrorCount)).build())
                .collect(Collectors.toList());
        List<MonitorRouteResult> routes = routeStatMapper.selectList(routeWrapper(query)).stream()
                .collect(Collectors.groupingBy(MonitorRouteDailyStatDO::getPagePath)).entrySet().stream()
                .map(entry -> routeResult(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(MonitorRouteResult::getPvCount).reversed()).limit(20)
                .collect(Collectors.toList());
        return MonitorTrafficResult.builder().trends(trends).topRoutes(routes).build();
    }

    /**
     * 查询性能指标 P75 和慢页面排行。
     */
    @Override
    public MonitorPerformanceResult findPerformance(MonitorQuery query) {
        if (!properties.isEnabled()) {
            return MonitorPerformanceResult.builder().slowRoutes(new ArrayList<>()).build();
        }
        if (isTodayQuery(query)) {
            return findTodayPerformance(query);
        }
        List<MonitorDailyStatDO> stats = dailyStatMapper.selectList(dailyWrapper(query));
        List<MonitorRouteResult> routes = routeStatMapper.selectList(routeWrapper(query)).stream()
                .collect(Collectors.groupingBy(MonitorRouteDailyStatDO::getPagePath)).entrySet().stream()
                .map(entry -> routeResult(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(MonitorRouteResult::getLcpP75,
                        Comparator.nullsLast(Comparator.reverseOrder()))).limit(20).collect(Collectors.toList());
        return MonitorPerformanceResult.builder().fcpP75(max(stats, MonitorDailyStatDO::getFcpP75))
                .lcpP75(max(stats, MonitorDailyStatDO::getLcpP75)).inpP75(max(stats, MonitorDailyStatDO::getInpP75))
                .clsP75(max(stats, MonitorDailyStatDO::getClsP75)).ttfbP75(max(stats, MonitorDailyStatDO::getTtfbP75))
                .slowRoutes(routes).build();
    }

    /**
     * 按时间和错误条件分页查询错误日志。
     */
    @Override
    public PageResult<MonitorErrorResult> findErrorPage(MonitorQuery query) {
        if (!properties.isEnabled()) {
            return emptyPage(query);
        }
        Page<MonitorErrorDO> page = errorMapper.selectPage(page(query), errorWrapper(query));
        List<MonitorErrorResult> data = page.getRecords().stream().map(this::toErrorResult)
                .collect(Collectors.toList());
        return PageResult.success(page, data);
    }

    /**
     * 查询指定错误记录并转换为返回对象。
     */
    @Override
    public MonitorErrorResult findErrorDetail(MonitorQuery query) {
        if (!properties.isEnabled()) {
            throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
        }
        MonitorErrorDO error = query.getId() == null ? null : errorMapper.selectById(query.getId());
        if (error == null) {
            throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
        }
        return toErrorResult(error);
    }

    /**
     * 按监控目标汇总所选时间内的可用率和最新状态。
     */
    @Override
    public List<MonitorUptimeResult> findUptime(MonitorQuery query) {
        if (!properties.isEnabled()) {
            return new ArrayList<>();
        }
        return heartbeatMapper.selectList(heartbeatWrapper(query)).stream()
                .collect(Collectors.groupingBy(MonitorHeartbeatDO::getTargetCode)).entrySet().stream()
                .map(entry -> uptimeResult(entry.getKey(), entry.getValue())).collect(Collectors.toList());
    }

    /**
     * 按时间和页面条件分页查询访问明细。
     */
    @Override
    public PageResult<MonitorVisitResult> findVisitPage(MonitorQuery query) {
        if (!properties.isEnabled()) {
            return emptyPage(query);
        }
        Page<MonitorUserVisitLogDO> page = visitMapper.selectPage(page(query), visitWrapper(query));
        List<MonitorVisitResult> data = page.getRecords().stream().map(item -> {
            MonitorVisitResult result = new MonitorVisitResult();
            BeanUtils.copyProperties(item, result);
            return result;
        }).collect(Collectors.toList());
        return PageResult.success(page, data);
    }

    /**
     * 构造每日总体统计查询条件。
     */
    private LambdaQueryWrapper<MonitorDailyStatDO> dailyWrapper(MonitorQuery query) {
        return Wrappers.<MonitorDailyStatDO>lambdaQuery().eq(hasText(query.getAppCode()),
                        MonitorDailyStatDO::getAppCode, query.getAppCode())
                .ge(query.getStartTime() != null, MonitorDailyStatDO::getStatDate, toDate(query.getStartTime()))
                .le(query.getEndTime() != null, MonitorDailyStatDO::getStatDate, toDate(query.getEndTime()))
                .orderByAsc(MonitorDailyStatDO::getStatDate);
    }

    /**
     * 构造每日页面统计查询条件。
     */
    private LambdaQueryWrapper<MonitorRouteDailyStatDO> routeWrapper(MonitorQuery query) {
        return Wrappers.<MonitorRouteDailyStatDO>lambdaQuery().eq(hasText(query.getAppCode()),
                        MonitorRouteDailyStatDO::getAppCode, query.getAppCode())
                .ge(query.getStartTime() != null, MonitorRouteDailyStatDO::getStatDate, toDate(query.getStartTime()))
                .le(query.getEndTime() != null, MonitorRouteDailyStatDO::getStatDate, toDate(query.getEndTime()));
    }

    /**
     * 构造错误日志筛选和倒序条件。
     */
    private LambdaQueryWrapper<MonitorErrorDO> errorWrapper(MonitorQuery query) {
        return Wrappers.<MonitorErrorDO>lambdaQuery().eq(hasText(query.getAppCode()), MonitorErrorDO::getAppCode,
                        query.getAppCode()).eq(hasText(query.getReleaseVersion()), MonitorErrorDO::getReleaseVersion,
                        query.getReleaseVersion()).eq(hasText(query.getErrorType()), MonitorErrorDO::getErrorType,
                        query.getErrorType()).ge(query.getStartTime() != null, MonitorErrorDO::getReportTime,
                        query.getStartTime()).lt(query.getEndTime() != null, MonitorErrorDO::getReportTime,
                        query.getEndTime()).and(hasText(query.getKeyword()), wrapper -> wrapper
                        .like(MonitorErrorDO::getMessage, query.getKeyword()).or()
                        .like(MonitorErrorDO::getFingerprint, query.getKeyword()))
                .orderByDesc(MonitorErrorDO::getReportTime);
    }

    /**
     * 构造访问日志筛选和倒序条件。
     */
    private LambdaQueryWrapper<MonitorUserVisitLogDO> visitWrapper(MonitorQuery query) {
        return Wrappers.<MonitorUserVisitLogDO>lambdaQuery().eq(hasText(query.getAppCode()),
                        MonitorUserVisitLogDO::getAppCode, query.getAppCode())
                .eq(hasText(query.getReleaseVersion()), MonitorUserVisitLogDO::getReleaseVersion,
                        query.getReleaseVersion())
                .ge(query.getStartTime() != null, MonitorUserVisitLogDO::getReportTime, query.getStartTime())
                .lt(query.getEndTime() != null, MonitorUserVisitLogDO::getReportTime, query.getEndTime())
                .and(hasText(query.getKeyword()), wrapper -> wrapper
                        .like(MonitorUserVisitLogDO::getPageTitle, query.getKeyword()).or()
                        .like(MonitorUserVisitLogDO::getPagePath, query.getKeyword()).or()
                        .like(MonitorUserVisitLogDO::getUserName, query.getKeyword()))
                .orderByDesc(MonitorUserVisitLogDO::getReportTime);
    }

    /**
     * 构造 Web Vitals 原始数据查询条件。
     */
    private LambdaQueryWrapper<MonitorWebVitalDO> vitalWrapper(MonitorQuery query) {
        return Wrappers.<MonitorWebVitalDO>lambdaQuery().eq(hasText(query.getAppCode()),
                        MonitorWebVitalDO::getAppCode, query.getAppCode())
                .eq(hasText(query.getReleaseVersion()), MonitorWebVitalDO::getReleaseVersion,
                        query.getReleaseVersion()).ge(query.getStartTime() != null, MonitorWebVitalDO::getReportTime,
                        query.getStartTime()).lt(query.getEndTime() != null, MonitorWebVitalDO::getReportTime,
                        query.getEndTime());
    }

    /**
     * 构造心跳记录时间范围查询条件。
     */
    private LambdaQueryWrapper<MonitorHeartbeatDO> heartbeatWrapper(MonitorQuery query) {
        return Wrappers.<MonitorHeartbeatDO>lambdaQuery()
                .ge(query.getStartTime() != null, MonitorHeartbeatDO::getCheckTime, query.getStartTime())
                .lt(query.getEndTime() != null, MonitorHeartbeatDO::getCheckTime, query.getEndTime())
                .orderByDesc(MonitorHeartbeatDO::getCheckTime);
    }

    /**
     * 根据统一查询对象创建 MyBatis-Plus 分页参数。
     */
    private <T> Page<T> page(MonitorQuery query) {
        return new Page<>(query.getCurrent() == null ? 1 : query.getCurrent(),
                query.getSize() == null ? 20 : query.getSize());
    }

    /**
     * 在监控关闭时返回结构完整的空分页。
     */
    private <T> PageResult<T> emptyPage(MonitorQuery query) {
        return PageResult.success(page(query), new ArrayList<>());
    }

    /**
     * 从当天原始数据实时计算概览，避免依赖次日聚合任务。
     */
    private MonitorOverviewResult findTodayOverview(MonitorQuery query) {
        List<MonitorUserVisitLogDO> visits = visitMapper.selectList(visitWrapper(query));
        List<MonitorErrorDO> errors = errorMapper.selectList(errorWrapper(query));
        List<MonitorWebVitalDO> vitals = vitalMapper.selectList(vitalWrapper(query));
        List<MonitorHeartbeatDO> heartbeats = heartbeatMapper.selectList(heartbeatWrapper(query));
        long pv = visits.size();
        return MonitorOverviewResult.builder().pvCount(pv)
                .uvCount(distinct(visits, MonitorUserVisitLogDO::getVisitorId))
                .sessionCount(distinct(visits, MonitorUserVisitLogDO::getSessionId))
                .loginUserCount(distinct(visits, MonitorUserVisitLogDO::getUserUuid))
                .errorCount((long) errors.size()).errorRate(rate(errors.size(), pv))
                .lcpP75(vitalP75(vitals, "LCP")).inpP75(vitalP75(vitals, "INP"))
                .clsP75(vitalP75(vitals, "CLS")).uptimeRate(uptimeRate(heartbeats)).build();
    }

    /**
     * 从当天原始访问与错误数据实时计算流量分析。
     */
    private MonitorTrafficResult findTodayTraffic(MonitorQuery query) {
        List<MonitorUserVisitLogDO> visits = visitMapper.selectList(visitWrapper(query));
        List<MonitorErrorDO> errors = errorMapper.selectList(errorWrapper(query));
        MonitorDailyTrendResult trend = MonitorDailyTrendResult.builder().date(query.getStartTime().toLocalDate())
                .pvCount((long) visits.size()).uvCount(distinct(visits, MonitorUserVisitLogDO::getVisitorId))
                .sessionCount(distinct(visits, MonitorUserVisitLogDO::getSessionId))
                .errorCount((long) errors.size()).build();
        List<MonitorRouteResult> routes = visits.stream()
                .collect(Collectors.groupingBy(MonitorUserVisitLogDO::getPagePath))
                .entrySet().stream().map(entry -> liveRouteResult(entry.getKey(), entry.getValue(), new ArrayList<>(),
                        errors)).sorted(Comparator.comparing(MonitorRouteResult::getPvCount).reversed()).limit(20)
                .collect(Collectors.toList());
        return MonitorTrafficResult.builder().trends(List.of(trend)).topRoutes(routes).build();
    }

    /**
     * 从当天原始性能数据实时计算 P75 和慢页面排行。
     */
    private MonitorPerformanceResult findTodayPerformance(MonitorQuery query) {
        List<MonitorUserVisitLogDO> visits = visitMapper.selectList(visitWrapper(query));
        List<MonitorWebVitalDO> vitals = vitalMapper.selectList(vitalWrapper(query));
        Map<String, List<MonitorUserVisitLogDO>> visitsByPath = visits.stream()
                .collect(Collectors.groupingBy(MonitorUserVisitLogDO::getPagePath));
        List<MonitorRouteResult> routes = vitals.stream().collect(Collectors.groupingBy(MonitorWebVitalDO::getPagePath))
                .entrySet().stream().map(entry -> liveRouteResult(entry.getKey(),
                        visitsByPath.getOrDefault(entry.getKey(), new ArrayList<>()), entry.getValue(),
                        new ArrayList<>()))
                .sorted(Comparator.comparing(MonitorRouteResult::getLcpP75,
                        Comparator.nullsLast(Comparator.reverseOrder()))).limit(20).collect(Collectors.toList());
        return MonitorPerformanceResult.builder().fcpP75(vitalP75(vitals, "FCP"))
                .lcpP75(vitalP75(vitals, "LCP")).inpP75(vitalP75(vitals, "INP"))
                .clsP75(vitalP75(vitals, "CLS")).ttfbP75(vitalP75(vitals, "TTFB"))
                .slowRoutes(routes).build();
    }

    /**
     * 将指定页面的实时访问、性能和错误数据组装为页面指标。
     */
    private MonitorRouteResult liveRouteResult(String path, List<MonitorUserVisitLogDO> visits,
                                                List<MonitorWebVitalDO> vitals, List<MonitorErrorDO> errors) {
        String title = visits.stream().map(MonitorUserVisitLogDO::getPageTitle).filter(Objects::nonNull)
                .findFirst().orElse(path);
        long errorCount = errors.stream().filter(item -> Objects.equals(path, item.getPagePath())).count();
        return MonitorRouteResult.builder().pagePath(path).pageTitle(title).pvCount((long) visits.size())
                .uvCount(distinct(visits, MonitorUserVisitLogDO::getVisitorId)).errorCount(errorCount)
                .lcpP75(vitalP75(vitals, "LCP")).inpP75(vitalP75(vitals, "INP"))
                .clsP75(vitalP75(vitals, "CLS")).build();
    }

    /**
     * 判断查询范围是否完全位于当天，以选择实时原始数据路径。
     */
    private boolean isTodayQuery(MonitorQuery query) {
        LocalDate today = LocalDate.now();
        return query.getStartTime() != null && query.getEndTime() != null
                && today.equals(query.getStartTime().toLocalDate())
                && today.equals(query.getEndTime().toLocalDate());
    }

    /**
     * 统计非空业务标识的去重数量。
     */
    private <T> long distinct(List<T> values, Function<T, String> mapper) {
        return values.stream().map(mapper).filter(value -> value != null && !value.isBlank()).distinct().count();
    }

    /**
     * 使用最近秩法计算原始性能指标的 P75。
     */
    private BigDecimal vitalP75(List<MonitorWebVitalDO> vitals, String metricName) {
        List<BigDecimal> values = vitals.stream().filter(item -> metricName.equals(item.getMetricName()))
                .map(MonitorWebVitalDO::getMetricValue).filter(Objects::nonNull).sorted().collect(Collectors.toList());
        if (values.isEmpty()) {
            return null;
        }
        return values.get(Math.max(0, (int) Math.ceil(values.size() * 0.75D) - 1));
    }

    /**
     * 累加总体日统计中的指定计数字段。
     */
    private long sum(List<MonitorDailyStatDO> stats, Function<MonitorDailyStatDO, Long> mapper) {
        return stats.stream().map(mapper).filter(Objects::nonNull).mapToLong(Long::longValue).sum();
    }

    /**
     * 取得总体日统计中指定性能字段的最大值。
     */
    private BigDecimal max(List<MonitorDailyStatDO> stats, Function<MonitorDailyStatDO, BigDecimal> mapper) {
        return stats.stream().map(mapper).filter(Objects::nonNull).max(BigDecimal::compareTo).orElse(null);
    }

    /**
     * 合并多天的同页面统计并保留最新页面标题。
     */
    private MonitorRouteResult routeResult(String path, List<MonitorRouteDailyStatDO> stats) {
        MonitorRouteDailyStatDO latest = stats.stream().max(Comparator.comparing(MonitorRouteDailyStatDO::getStatDate))
                .orElse(new MonitorRouteDailyStatDO());
        return MonitorRouteResult.builder().pagePath(path).pageTitle(latest.getPageTitle())
                .pvCount(routeSum(stats, MonitorRouteDailyStatDO::getPvCount))
                .uvCount(routeSum(stats, MonitorRouteDailyStatDO::getUvCount))
                .errorCount(routeSum(stats, MonitorRouteDailyStatDO::getErrorCount))
                .lcpP75(routeMax(stats, MonitorRouteDailyStatDO::getLcpP75))
                .inpP75(routeMax(stats, MonitorRouteDailyStatDO::getInpP75))
                .clsP75(routeMax(stats, MonitorRouteDailyStatDO::getClsP75)).build();
    }

    /**
     * 累加页面日统计中的指定计数字段。
     */
    private long routeSum(List<MonitorRouteDailyStatDO> stats, Function<MonitorRouteDailyStatDO, Long> mapper) {
        return stats.stream().map(mapper).filter(Objects::nonNull).mapToLong(Long::longValue).sum();
    }

    /**
     * 取得页面日统计中指定性能字段的最大值。
     */
    private BigDecimal routeMax(List<MonitorRouteDailyStatDO> stats,
                                Function<MonitorRouteDailyStatDO, BigDecimal> mapper) {
        return stats.stream().map(mapper).filter(Objects::nonNull).max(BigDecimal::compareTo).orElse(null);
    }

    /**
     * 将错误实体转换为后台返回对象。
     */
    private MonitorErrorResult toErrorResult(MonitorErrorDO item) {
        MonitorErrorResult result = new MonitorErrorResult();
        BeanUtils.copyProperties(item, result);
        return result;
    }

    /**
     * 汇总单个监控目标的可用率并选择最新心跳状态。
     */
    private MonitorUptimeResult uptimeResult(String targetCode, List<MonitorHeartbeatDO> rows) {
        MonitorHeartbeatDO latest = rows.stream().max(Comparator.comparing(MonitorHeartbeatDO::getCheckTime))
                .orElseThrow();
        return MonitorUptimeResult.builder().targetCode(targetCode).uptimeRate(uptimeRate(rows))
                .latestStatusCode(latest.getStatusCode()).latestResponseTimeMs(latest.getResponseTimeMs())
                .sslExpireTime(latest.getSslExpireTime()).latestCheckTime(latest.getCheckTime()).build();
    }

    /**
     * 根据成功心跳占比计算百分制可用率。
     */
    private BigDecimal uptimeRate(List<MonitorHeartbeatDO> rows) {
        if (rows.isEmpty()) {
            return BigDecimal.ZERO;
        }
        long up = rows.stream().filter(row -> Boolean.TRUE.equals(row.getIsUp())).count();
        return BigDecimal.valueOf(up).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(rows.size()), 2, RoundingMode.HALF_UP);
    }

    /**
     * 安全计算百分比并保留两位小数。
     */
    private BigDecimal rate(long numerator, long denominator) {
        return denominator == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(numerator).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(denominator), 2, RoundingMode.HALF_UP);
    }

    /**
     * 将可空时间转换为聚合表使用的日期。
     */
    private LocalDate toDate(java.time.LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.toLocalDate();
    }

    /**
     * 判断可选文本筛选条件是否有效。
     */
    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
