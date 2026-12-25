package com.terminal.monitor.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import com.terminal.monitor.model.result.MonitorHourlyTrafficResult;
import com.terminal.monitor.model.result.MonitorOverviewResult;
import com.terminal.monitor.model.result.MonitorPerformanceResult;
import com.terminal.monitor.model.result.MonitorRouteResult;
import com.terminal.monitor.model.result.MonitorTrafficResult;
import com.terminal.monitor.model.result.MonitorUptimeDashboardResult;
import com.terminal.monitor.model.result.MonitorUptimeDailyResult;
import com.terminal.monitor.model.result.MonitorUptimeFailureResult;
import com.terminal.monitor.model.result.MonitorUptimeResult;
import com.terminal.monitor.model.result.MonitorUptimeTrendResult;
import com.terminal.monitor.model.result.MonitorVisitLocationResult;
import com.terminal.monitor.model.result.MonitorVisitHourlyResult;
import com.terminal.monitor.model.result.MonitorVisitIpStatResult;
import com.terminal.monitor.model.result.MonitorVisitResult;
import com.terminal.monitor.service.MonitorQueryService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class MonitorQueryServiceImpl implements MonitorQueryService {

    private static final DateTimeFormatter VISIT_HOUR_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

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
     *
     * @param query 查询条件
     * @return 监控概览查询结果
     */
    @Override
    public MonitorOverviewResult findOverview(MonitorQuery query) {
        if (!properties.isEnabled()) {
            return MonitorOverviewResult.builder().pvCount(0L).uvCount(0L).sessionCount(0L).loginUserCount(0L)
                    .errorCount(0L).errorRate(BigDecimal.ZERO).uptimeRate(BigDecimal.ZERO).build();
        }
        if (includesToday(query)) {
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
     *
     * @param query 查询条件
     * @return 访问流量查询结果
     */
    @Override
    public MonitorTrafficResult findTraffic(MonitorQuery query) {
        if (!properties.isEnabled()) {
            return MonitorTrafficResult.builder().trends(new ArrayList<>()).topRoutes(new ArrayList<>())
                    .hourlyVisits(new ArrayList<>()).build();
        }
        if (includesToday(query)) {
            return findRawTraffic(query);
        }
        List<MonitorDailyStatDO> stats = dailyStatMapper.selectList(dailyWrapper(query));
        List<MonitorRouteDailyStatDO> routeStats = routeStatMapper.selectList(routeWrapper(query));
        if (stats.isEmpty() || routeStats.isEmpty()) {
            return findRawTraffic(query);
        }
        List<MonitorDailyTrendResult> trends = stats.stream()
                .collect(Collectors.groupingBy(MonitorDailyStatDO::getStatDate, LinkedHashMap::new,
                        Collectors.toList()))
                .entrySet().stream().map(entry -> MonitorDailyTrendResult.builder().date(entry.getKey())
                        .pvCount(sum(entry.getValue(), MonitorDailyStatDO::getPvCount))
                        .uvCount(sum(entry.getValue(), MonitorDailyStatDO::getUvCount))
                        .sessionCount(sum(entry.getValue(), MonitorDailyStatDO::getSessionCount))
                        .errorCount(sum(entry.getValue(), MonitorDailyStatDO::getErrorCount)).build())
                .collect(Collectors.toList());
        List<MonitorRouteResult> routes = routeStats.stream()
                .collect(Collectors.groupingBy(MonitorRouteDailyStatDO::getPagePath)).entrySet().stream()
                .map(entry -> routeResult(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(MonitorRouteResult::getPvCount).reversed()).limit(20)
                .collect(Collectors.toList());
        return MonitorTrafficResult.builder().trends(trends).topRoutes(routes)
                .hourlyVisits(findHourlyVisits(query)).build();
    }

    /**
     * 查询性能指标 P75 和慢页面排行。
     *
     * @param query 查询条件
     * @return 性能指标查询结果
     */
    @Override
    public MonitorPerformanceResult findPerformance(MonitorQuery query) {
        if (!properties.isEnabled()) {
            return MonitorPerformanceResult.builder().slowRoutes(new ArrayList<>()).build();
        }
        if (includesToday(query)) {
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
     *
     * @param query 查询条件
     * @return 前端错误查询结果分页结果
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
     *
     * @param query 查询条件
     * @return 前端错误查询结果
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
     *
     * @param query 查询条件
     * @return 站点可用性查询结果列表
     */
    @Override
    public List<MonitorUptimeResult> findUptime(MonitorQuery query) {
        return findUptimeDashboard(query).getTargets();
    }

    /**
     * 查询可用性页面的总体指标、目标状态、趋势和故障记录。
     *
     * @param query 查询条件
     * @return 站点可用性页面数据
     */
    @Override
    public MonitorUptimeDashboardResult findUptimeDashboard(MonitorQuery query) {
        if (!properties.isEnabled()) {
            return emptyUptimeDashboard();
        }
        List<MonitorHeartbeatDO> rows = heartbeatMapper.selectList(heartbeatWrapper(query));
        List<MonitorUptimeResult> targets = rows.stream()
                .collect(Collectors.groupingBy(MonitorHeartbeatDO::getTargetCode, LinkedHashMap::new,
                        Collectors.toList())).entrySet().stream()
                .map(entry -> uptimeResult(entry.getKey(), entry.getValue())).collect(Collectors.toList());
        return MonitorUptimeDashboardResult.builder().uptimeRate(uptimeRate(rows))
                .sslExpireTime(findEarliestSslExpireTime(targets)).targets(targets)
                .dailyStatus(buildUptimeDailyStatus(rows, query)).responseTrend(buildUptimeTrend(rows))
                .failureRecords(buildUptimeFailures(rows)).build();
    }

    /**
     * 按时间和页面条件分页查询访问明细。
     *
     * @param query 查询条件
     * @return 访问明细查询结果分页结果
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
     * 按日期和小时聚合访问日志，并补齐查询时间段内没有访问的小时。
     *
     * @param query 查询条件
     * @return 逐小时访问统计结果列表
     */
    @Override
    public List<MonitorVisitHourlyResult> findVisitHourlyTrend(MonitorQuery query) {
        if (!properties.isEnabled()) {
            return new ArrayList<>();
        }
        QueryWrapper<MonitorUserVisitLogDO> wrapper = new QueryWrapper<>();
        String hourExpression = "DATE_FORMAT(report_time, '%Y-%m-%d %H:00:00')";
        wrapper.select(hourExpression + " AS visit_hour", "COUNT(*) AS visit_count")
                .eq(hasText(query.getAppCode()), "app_code", query.getAppCode())
                .eq(hasText(query.getReleaseVersion()), "release_version", query.getReleaseVersion())
                .ge(query.getStartTime() != null, "report_time", query.getStartTime())
                .lt(query.getEndTime() != null, "report_time", query.getEndTime())
                .groupBy(hourExpression).orderByAsc(hourExpression);
        Map<LocalDateTime, Long> counts = new LinkedHashMap<>();
        visitMapper.selectMaps(wrapper).forEach(row -> {
            LocalDateTime hour = LocalDateTime.parse(row.get("visit_hour").toString(), VISIT_HOUR_FORMAT);
            counts.put(hour, ((Number) row.get("visit_count")).longValue());
        });
        LocalDateTime start = query.getStartTime().withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = query.getEndTime().minusNanos(1).withMinute(0).withSecond(0).withNano(0);
        List<MonitorVisitHourlyResult> result = new ArrayList<>();
        for (LocalDateTime hour = start; !hour.isAfter(end); hour = hour.plusHours(1)) {
            result.add(MonitorVisitHourlyResult.builder().time(hour)
                    .visitCount(counts.getOrDefault(hour, 0L)).build());
        }
        return result;
    }

    /**
     * 按筛选条件聚合全部访问记录的归属地，供监控图表展示。
     *
     * @param query 查询条件
     * @return 访问归属地统计结果列表
     */
    @Override
    public List<MonitorVisitLocationResult> findVisitLocationStats(MonitorQuery query) {
        if (!properties.isEnabled()) {
            return new ArrayList<>();
        }
        QueryWrapper<MonitorUserVisitLogDO> wrapper = visitStatsWrapper(query)
                .select("location", "COUNT(*) AS visit_count")
                .groupBy("location")
                .orderByDesc("visit_count");
        Map<String, Long> locationCounts = new LinkedHashMap<>();
        visitMapper.selectMaps(wrapper).forEach(row -> {
            Object locationValue = row.get("location");
            String location = locationValue == null ? "未知" : locationValue.toString().trim();
            if (location.isBlank()) {
                location = "未知";
            }
            Object countValue = row.get("visit_count");
            long count = countValue instanceof Number ? ((Number) countValue).longValue() : 0L;
            locationCounts.merge(location, count, Long::sum);
        });
        return locationCounts.entrySet().stream()
                .map(entry -> MonitorVisitLocationResult.builder().location(entry.getKey())
                        .visitCount(entry.getValue()).build())
                .collect(Collectors.toList());
    }

    /**
     * 直接从访问日志统计服务器当天的访问量，避免当天日聚合尚未生成时漏计。
     *
     * @param query 监控查询条件，提供应用和发布版本筛选
     * @return 今日访问总量，监控关闭时为零
     */
    @Override
    public long findVisitTodayCount(MonitorQuery query) {
        if (!properties.isEnabled()) {
            return 0L;
        }
        return visitMapper.selectCount(todayVisitWrapper(query));
    }

    /**
     * 聚合服务器当日的访问 IP，合并缺失的 IP 分组后按访问次数分页。
     *
     * @param query 监控查询条件
     * @return 当日 IP 排行及分页信息，监控关闭时返回空分页
     */
    @Override
    public PageResult<MonitorVisitIpStatResult> findVisitIpStats(MonitorQuery query) {
        if (!properties.isEnabled()) {
            return emptyPage(query);
        }
        QueryWrapper<MonitorUserVisitLogDO> wrapper = todayVisitWrapper(query)
                .select("ip_address", "MAX(location) AS location", "COUNT(*) AS visit_count")
                .groupBy("ip_address")
                .orderByDesc("visit_count")
                .orderByAsc("ip_address");
        Map<String, MonitorVisitIpStatResult> stats = new LinkedHashMap<>();
        visitMapper.selectMaps(wrapper).forEach(row -> {
            String ipAddress = Objects.toString(row.get("ip_address"), "").strip();
            String location = Objects.toString(row.get("location"), "").strip();
            Object countValue = row.get("visit_count");
            long count = countValue instanceof Number ? ((Number) countValue).longValue() : 0L;
            MonitorVisitIpStatResult stat = stats.computeIfAbsent(ipAddress.isBlank() ? "未知" : ipAddress,
                    ip -> MonitorVisitIpStatResult.builder().ipAddress(ip).location("未知").visitCount(0L).build());
            stat.setVisitCount(stat.getVisitCount() + count);
            if (!location.isBlank() && !"未知".equals(location)
                    && ("未知".equals(stat.getLocation()) || location.compareTo(stat.getLocation()) > 0)) {
                stat.setLocation(location);
            }
        });
        long total = stats.size();
        long current = query.getCurrent() == null ? 1 : Math.max(1, query.getCurrent());
        long size = query.getSize() == null ? 10 : Math.max(1, query.getSize());
        if (total == 0 || current - 1 > (total - 1) / size) {
            return PageResult.success(total, current, size, List.of());
        }
        List<MonitorVisitIpStatResult> pageData = stats.values().stream()
                .sorted(Comparator.comparing(MonitorVisitIpStatResult::getVisitCount).reversed()
                        .thenComparing(MonitorVisitIpStatResult::getIpAddress))
                .skip((current - 1) * size)
                .limit(size)
                .collect(Collectors.toList());
        return PageResult.success(total, current, size, pageData);
    }

    /**
     * 统一今日总量和 IP 排行的服务器自然日范围及应用版本筛选。
     *
     * @param query 监控查询条件
     * @return 包含当日零点且排除次日零点的访问日志筛选条件
     */
    private QueryWrapper<MonitorUserVisitLogDO> todayVisitWrapper(MonitorQuery query) {
        LocalDate today = LocalDate.now();
        return new QueryWrapper<MonitorUserVisitLogDO>()
                .eq(hasText(query.getAppCode()), "app_code", query.getAppCode())
                .eq(hasText(query.getReleaseVersion()), "release_version", query.getReleaseVersion())
                .ge("report_time", today.atStartOfDay())
                .lt("report_time", today.plusDays(1).atStartOfDay());
    }

    /**
     * 为归属地统计应用所选时段，并将关键词匹配限制在独立的条件组内。
     *
     * @param query 监控查询条件
     * @return 原始访问日志的聚合筛选条件
     */
    private QueryWrapper<MonitorUserVisitLogDO> visitStatsWrapper(MonitorQuery query) {
        return new QueryWrapper<MonitorUserVisitLogDO>()
                .eq(hasText(query.getAppCode()), "app_code", query.getAppCode())
                .eq(hasText(query.getReleaseVersion()), "release_version", query.getReleaseVersion())
                .ge(query.getStartTime() != null, "report_time", query.getStartTime())
                .lt(query.getEndTime() != null, "report_time", query.getEndTime())
                .and(hasText(query.getKeyword()), condition -> condition
                        .like("page_title", query.getKeyword()).or()
                        .like("page_path", query.getKeyword()).or()
                        .like("user_name", query.getKeyword()));
    }

    /**
     * 构造每日总体统计查询条件。
     *
     * @param query 查询条件
     * @return 数据库查询条件
     */
    private LambdaQueryWrapper<MonitorDailyStatDO> dailyWrapper(MonitorQuery query) {
        return Wrappers.<MonitorDailyStatDO>lambdaQuery().eq(hasText(query.getAppCode()),
                        MonitorDailyStatDO::getAppCode, query.getAppCode())
                .ge(query.getStartTime() != null, MonitorDailyStatDO::getStatDate, toDate(query.getStartTime()))
                .le(query.getEndTime() != null, MonitorDailyStatDO::getStatDate,
                        lastIncludedDate(query.getEndTime()))
                .orderByAsc(MonitorDailyStatDO::getStatDate);
    }

    /**
     * 构造每日页面统计查询条件。
     *
     * @param query 查询条件
     * @return 数据库查询条件
     */
    private LambdaQueryWrapper<MonitorRouteDailyStatDO> routeWrapper(MonitorQuery query) {
        return Wrappers.<MonitorRouteDailyStatDO>lambdaQuery().eq(hasText(query.getAppCode()),
                        MonitorRouteDailyStatDO::getAppCode, query.getAppCode())
                .ge(query.getStartTime() != null, MonitorRouteDailyStatDO::getStatDate, toDate(query.getStartTime()))
                .le(query.getEndTime() != null, MonitorRouteDailyStatDO::getStatDate,
                        lastIncludedDate(query.getEndTime()));
    }

    /**
     * 构造错误日志筛选和倒序条件。
     *
     * @param query 查询条件
     * @return 数据库查询条件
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
     *
     * @param query 查询条件
     * @return 数据库查询条件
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
                        .like(MonitorUserVisitLogDO::getNickName, query.getKeyword()))
                .orderByDesc(MonitorUserVisitLogDO::getReportTime);
    }

    /**
     * 构造 Web Vitals 原始数据查询条件。
     *
     * @param query 查询条件
     * @return 数据库查询条件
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
     *
     * @param query 查询条件
     * @return 数据库查询条件
     */
    private LambdaQueryWrapper<MonitorHeartbeatDO> heartbeatWrapper(MonitorQuery query) {
        return Wrappers.<MonitorHeartbeatDO>lambdaQuery()
                .ge(query.getStartTime() != null, MonitorHeartbeatDO::getCheckTime, query.getStartTime())
                .lt(query.getEndTime() != null, MonitorHeartbeatDO::getCheckTime, query.getEndTime())
                .orderByDesc(MonitorHeartbeatDO::getCheckTime);
    }

    /**
     * 根据统一查询对象创建 MyBatis-Plus 分页参数。
     *
     * @param query 查询条件
     * @param <T> 业务数据类型
     * @return 根据统一查询对象创建 MyBatis-Plus 分页参数
     */
    private <T> Page<T> page(MonitorQuery query) {
        return new Page<>(query.getCurrent() == null ? 1 : query.getCurrent(),
                query.getSize() == null ? 10 : query.getSize());
    }

    /**
     * 在监控关闭时返回结构完整的空分页。
     *
     * @param query 查询条件
     * @param <T> 业务数据类型
     * @return 在监控关闭时返回结构完整的空分页
     */
    private <T> PageResult<T> emptyPage(MonitorQuery query) {
        return PageResult.success(page(query), new ArrayList<>());
    }

    /**
     * 从当天原始数据实时计算概览，避免依赖次日聚合任务。
     *
     * @param query 查询条件
     * @return 监控概览查询结果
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
     * 从原始访问与错误数据实时计算流量分析，作为日聚合数据缺失时的回退路径。
     *
     * @param query 查询条件
     * @return 访问流量查询结果
     */
    private MonitorTrafficResult findRawTraffic(MonitorQuery query) {
        List<MonitorUserVisitLogDO> visits = visitMapper.selectList(visitWrapper(query));
        List<MonitorErrorDO> errors = errorMapper.selectList(errorWrapper(query));
        Map<LocalDate, List<MonitorUserVisitLogDO>> visitsByDate = visits.stream()
                .filter(item -> item.getReportTime() != null)
                .collect(Collectors.groupingBy(item -> item.getReportTime().toLocalDate()));
        Map<LocalDate, List<MonitorErrorDO>> errorsByDate = errors.stream()
                .filter(item -> item.getReportTime() != null)
                .collect(Collectors.groupingBy(item -> item.getReportTime().toLocalDate()));
        Set<LocalDate> dates = new TreeSet<>();
        dates.addAll(visitsByDate.keySet());
        dates.addAll(errorsByDate.keySet());
        List<MonitorDailyTrendResult> trends = dates.stream().map(date -> {
            List<MonitorUserVisitLogDO> dateVisits = visitsByDate.getOrDefault(date, new ArrayList<>());
            List<MonitorErrorDO> dateErrors = errorsByDate.getOrDefault(date, new ArrayList<>());
            return MonitorDailyTrendResult.builder().date(date).pvCount((long) dateVisits.size())
                    .uvCount(distinct(dateVisits, MonitorUserVisitLogDO::getVisitorId))
                    .sessionCount(distinct(dateVisits, MonitorUserVisitLogDO::getSessionId))
                    .errorCount((long) dateErrors.size()).build();
        }).collect(Collectors.toList());
        List<MonitorRouteResult> routes = visits.stream().filter(item -> item.getPagePath() != null)
                .collect(Collectors.groupingBy(MonitorUserVisitLogDO::getPagePath))
                .entrySet().stream().map(entry -> liveRouteResult(entry.getKey(), entry.getValue(), new ArrayList<>(),
                        errors)).sorted(Comparator.comparing(MonitorRouteResult::getPvCount).reversed()).limit(20)
                .collect(Collectors.toList());
        return MonitorTrafficResult.builder().trends(trends).topRoutes(routes)
                .hourlyVisits(buildHourlyVisits(visits)).build();
    }

    /**
     * 按访问记录的服务端接收时间统计全天各小时访问量。
     *
     * @param query 查询条件
     * @return 逐小时流量统计结果列表
     */
    private List<MonitorHourlyTrafficResult> findHourlyVisits(MonitorQuery query) {
        QueryWrapper<MonitorUserVisitLogDO> wrapper = new QueryWrapper<>();
        wrapper.select("HOUR(report_time) AS visit_hour", "COUNT(*) AS visit_count")
                .eq(hasText(query.getAppCode()), "app_code", query.getAppCode())
                .ge(query.getStartTime() != null, "report_time", query.getStartTime())
                .lt(query.getEndTime() != null, "report_time", query.getEndTime())
                .groupBy("HOUR(report_time)").orderByAsc("HOUR(report_time)");
        Map<Integer, Long> counts = visitMapper.selectMaps(wrapper).stream().collect(Collectors.toMap(
                row -> ((Number) row.get("visit_hour")).intValue(),
                row -> ((Number) row.get("visit_count")).longValue(), Long::sum));
        return hourlyResults(counts);
    }

    /**
     * 从当天已查询的访问记录中构造小时访问量，避免重复访问数据库。
     *
     * @param visits 用户页面访问日志实体列表
     * @return 逐小时流量统计结果列表
     */
    private List<MonitorHourlyTrafficResult> buildHourlyVisits(List<MonitorUserVisitLogDO> visits) {
        Map<Integer, Long> counts = visits.stream().filter(item -> item.getReportTime() != null)
                .collect(Collectors.groupingBy(item -> item.getReportTime().getHour(), Collectors.counting()));
        return hourlyResults(counts);
    }

    /**
     * 补齐 24 个小时桶，保证前端横轴始终按 00 点至 23 点展示。
     *
     * @param counts 每小时访问量映射
     * @return 逐小时流量统计结果列表
     */
    private List<MonitorHourlyTrafficResult> hourlyResults(Map<Integer, Long> counts) {
        return IntStream.range(0, 24).mapToObj(hour -> MonitorHourlyTrafficResult.builder().hour(hour)
                .pvCount(counts.getOrDefault(hour, 0L)).build()).collect(Collectors.toList());
    }

    /**
     * 从当天原始性能数据实时计算 P75 和慢页面排行。
     *
     * @param query 查询条件
     * @return 性能指标查询结果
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
     *
     * @param path 路径
     * @param visits 用户页面访问日志实体列表
     * @param vitals 页面性能指标实体列表
     * @param errors 前端错误日志实体列表
     * @return 页面指标查询结果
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
     * 判断查询范围是否包含当天，以确保实时数据不会被日聚合结果遗漏。
     *
     * @param query 查询条件
     * @return 查询范围是否包含当天
     */
    private boolean includesToday(MonitorQuery query) {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime tomorrowStart = today.plusDays(1).atStartOfDay();
        return (query.getStartTime() == null || query.getStartTime().isBefore(tomorrowStart))
                && (query.getEndTime() == null || query.getEndTime().isAfter(todayStart));
    }

    /**
     * 统计非空业务标识的去重数量。
     *
     * @param values 待统计的数据列表
     * @param mapper 业务字段提取函数
     * @param <T> 业务数据类型
     * @return 去重后的业务标识数量
     */
    private <T> long distinct(List<T> values, Function<T, String> mapper) {
        return values.stream().map(mapper).filter(value -> value != null && !value.isBlank()).distinct().count();
    }

    /**
     * 使用最近秩法计算原始性能指标的 P75。
     *
     * @param vitals 页面性能指标实体列表
     * @param metricName 性能指标名称
     * @return 性能指标的第75百分位值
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
     *
     * @param stats 监控每日总体统计实体列表
     * @param mapper 业务字段提取函数
     * @return 指定计数字段的合计值
     */
    private long sum(List<MonitorDailyStatDO> stats, Function<MonitorDailyStatDO, Long> mapper) {
        return stats.stream().map(mapper).filter(Objects::nonNull).mapToLong(Long::longValue).sum();
    }

    /**
     * 取得总体日统计中指定性能字段的最大值。
     *
     * @param stats 监控每日总体统计实体列表
     * @param mapper 业务字段提取函数
     * @return 指定性能字段的最大值
     */
    private BigDecimal max(List<MonitorDailyStatDO> stats, Function<MonitorDailyStatDO, BigDecimal> mapper) {
        return stats.stream().map(mapper).filter(Objects::nonNull).max(BigDecimal::compareTo).orElse(null);
    }

    /**
     * 合并多天的同页面统计并保留最新页面标题。
     *
     * @param path 路径
     * @param stats 监控页面每日统计实体列表
     * @return 页面指标查询结果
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
     *
     * @param stats 监控页面每日统计实体列表
     * @param mapper 业务字段提取函数
     * @return 页面计数字段的合计值
     */
    private long routeSum(List<MonitorRouteDailyStatDO> stats, Function<MonitorRouteDailyStatDO, Long> mapper) {
        return stats.stream().map(mapper).filter(Objects::nonNull).mapToLong(Long::longValue).sum();
    }

    /**
     * 取得页面日统计中指定性能字段的最大值。
     *
     * @param stats 监控页面每日统计实体列表
     * @param mapper 业务字段提取函数
     * @return 页面性能字段的最大值
     */
    private BigDecimal routeMax(List<MonitorRouteDailyStatDO> stats,
                                Function<MonitorRouteDailyStatDO, BigDecimal> mapper) {
        return stats.stream().map(mapper).filter(Objects::nonNull).max(BigDecimal::compareTo).orElse(null);
    }

    /**
     * 将错误实体转换为后台返回对象。
     *
     * @param item 前端错误日志实体
     * @return 前端错误查询结果
     */
    private MonitorErrorResult toErrorResult(MonitorErrorDO item) {
        MonitorErrorResult result = new MonitorErrorResult();
        BeanUtils.copyProperties(item, result);
        return result;
    }

    /**
     * 汇总单个监控目标的可用率并选择最新心跳状态。
     *
     * @param targetCode 心跳目标编码
     * @param rows 站点心跳记录实体列表
     * @return 站点可用性查询结果
     */
    private MonitorUptimeResult uptimeResult(String targetCode, List<MonitorHeartbeatDO> rows) {
        MonitorHeartbeatDO latest = rows.stream().max(Comparator.comparing(MonitorHeartbeatDO::getCheckTime))
                .orElseThrow();
        return MonitorUptimeResult.builder().targetCode(targetCode).uptimeRate(uptimeRate(rows))
                .latestStatusCode(latest.getStatusCode()).latestResponseTimeMs(latest.getResponseTimeMs())
                .sslExpireTime(findLatestSslExpireTime(rows)).latestCheckTime(latest.getCheckTime()).build();
    }

    /**
     * 构造监控关闭时仍保持字段完整的可用性页面空数据。
     *
     * @return 站点可用性页面数据
     */
    private MonitorUptimeDashboardResult emptyUptimeDashboard() {
        return MonitorUptimeDashboardResult.builder().uptimeRate(BigDecimal.ZERO)
                .targets(new ArrayList<>()).dailyStatus(new ArrayList<>()).responseTrend(new ArrayList<>())
                .failureRecords(new ArrayList<>()).build();
    }

    /**
     * 按日期生成可用性状态方块，并为没有心跳记录的日期标记无数据。
     *
     * @param rows 站点心跳记录实体列表
     * @param query 查询条件
     * @return 每日可用性状态结果列表
     */
    private List<MonitorUptimeDailyResult> buildUptimeDailyStatus(List<MonitorHeartbeatDO> rows,
                                                                    MonitorQuery query) {
        LocalDate endDate = query.getEndTime() == null ? LocalDate.now()
                : query.getEndTime().minusNanos(1).toLocalDate();
        LocalDate startDate = query.getStartTime() == null ? endDate.minusDays(29)
                : query.getStartTime().toLocalDate();
        Map<LocalDate, List<MonitorHeartbeatDO>> rowsByDate = rows.stream()
                .filter(item -> item.getCheckTime() != null)
                .collect(Collectors.groupingBy(item -> item.getCheckTime().toLocalDate()));
        List<MonitorUptimeDailyResult> result = new ArrayList<>();
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            List<MonitorHeartbeatDO> dailyRows = rowsByDate.getOrDefault(date, new ArrayList<>());
            long failureCount = dailyRows.stream().filter(item -> !Boolean.TRUE.equals(item.getIsUp())).count();
            String status = dailyRows.isEmpty() ? "noData" : failureCount > 0 ? "down" : "up";
            String description = dailyRows.isEmpty() ? "暂无检查数据"
                    : failureCount > 0 ? failureCount + " 次检查异常" : dailyRows.size() + " 次检查正常";
            result.add(MonitorUptimeDailyResult.builder().date(date).status(status).description(description).build());
        }
        return result;
    }

    /**
     * 按小时聚合心跳响应时间，供可用性折线图展示。
     *
     * @param rows 站点心跳记录实体列表
     * @return 心跳耗时趋势结果列表
     */
    private List<MonitorUptimeTrendResult> buildUptimeTrend(List<MonitorHeartbeatDO> rows) {
        Map<LocalDateTime, List<MonitorHeartbeatDO>> rowsByHour = rows.stream()
                .filter(item -> item.getCheckTime() != null && item.getResponseTimeMs() != null)
                .collect(Collectors.groupingBy(item -> item.getCheckTime().withMinute(0).withSecond(0).withNano(0),
                        TreeMap::new, Collectors.toList()));
        return rowsByHour.entrySet().stream().map(entry -> {
            double average = entry.getValue().stream().map(MonitorHeartbeatDO::getResponseTimeMs)
                    .mapToInt(Integer::intValue).average().orElse(0D);
            return MonitorUptimeTrendResult.builder().time(entry.getKey())
                    .averageResponseTime(BigDecimal.valueOf(average).setScale(2, RoundingMode.HALF_UP))
                    .checkCount((long) entry.getValue().size()).build();
        }).collect(Collectors.toList());
    }

    /**
     * 提取最近的故障检查记录，并限制返回数量避免页面一次加载过多明细。
     *
     * @param rows 站点心跳记录实体列表
     * @return 心跳故障记录列表
     */
    private List<MonitorUptimeFailureResult> buildUptimeFailures(List<MonitorHeartbeatDO> rows) {
        return rows.stream().filter(item -> !Boolean.TRUE.equals(item.getIsUp()))
                .sorted(Comparator.comparing(MonitorHeartbeatDO::getCheckTime,
                        Comparator.nullsLast(Comparator.reverseOrder()))).limit(50)
                .map(item -> MonitorUptimeFailureResult.builder().id(item.getId()).targetCode(item.getTargetCode())
                        .targetUrl(item.getTargetUrl()).statusCode(item.getStatusCode())
                        .responseTimeMs(item.getResponseTimeMs()).errorMessage(item.getErrorMessage())
                        .checkTime(item.getCheckTime()).build()).collect(Collectors.toList());
    }

    /**
     * 从同一目标的心跳记录中取得最近一次成功读取到的证书时间。
     *
     * @param rows 站点心跳记录实体列表
     * @return 目标最近一次成功获取的证书到期时间
     */
    private LocalDateTime findLatestSslExpireTime(List<MonitorHeartbeatDO> rows) {
        return rows.stream().filter(item -> item.getSslExpireTime() != null)
                .max(Comparator.comparing(MonitorHeartbeatDO::getCheckTime,
                        Comparator.nullsFirst(Comparator.naturalOrder())))
                .map(MonitorHeartbeatDO::getSslExpireTime).orElse(null);
    }

    /**
     * 在各监控目标的最新证书中选择最早到期时间，作为页面风险提示。
     *
     * @param targets 站点可用性查询结果列表
     * @return 各目标证书中最早的到期时间
     */
    private LocalDateTime findEarliestSslExpireTime(List<MonitorUptimeResult> targets) {
        return targets.stream().map(MonitorUptimeResult::getSslExpireTime).filter(Objects::nonNull)
                .min(LocalDateTime::compareTo).orElse(null);
    }

    /**
     * 根据成功心跳占比计算百分制可用率。
     *
     * @param rows 站点心跳记录实体列表
     * @return 站点可用率百分比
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
     *
     * @param numerator 分子
     * @param denominator 分母
     * @return 保留两位小数的百分比
     */
    private BigDecimal rate(long numerator, long denominator) {
        return denominator == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(numerator).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(denominator), 2, RoundingMode.HALF_UP);
    }

    /**
     * 将可空时间转换为聚合表使用的日期。
     *
     * @param dateTime 待转换日期时间
     * @return 日期部分，输入为空时返回空值
     */
    private LocalDate toDate(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.toLocalDate();
    }

    /**
     * 将不含的结束时刻换算为日汇总表最后应包含的日期。
     *
     * @param endTime 结束时间
     * @return 结束时刻之前最后应包含的自然日
     */
    private LocalDate lastIncludedDate(LocalDateTime endTime) {
        return endTime == null ? null : endTime.minusNanos(1).toLocalDate();
    }

    /**
     * 判断可选文本筛选条件是否有效。
     *
     * @param value 待处理值
     * @return 文本筛选条件是否有效
     */
    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
