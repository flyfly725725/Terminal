package com.terminal.monitor.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.terminal.common.domain.entity.MonitorDailyStatDO;
import com.terminal.common.domain.entity.MonitorErrorDO;
import com.terminal.common.domain.entity.MonitorRouteDailyStatDO;
import com.terminal.common.domain.entity.MonitorUserVisitLogDO;
import com.terminal.common.domain.entity.MonitorWebVitalDO;
import com.terminal.common.domain.mapper.MonitorDailyStatMapper;
import com.terminal.common.domain.mapper.MonitorErrorMapper;
import com.terminal.common.domain.mapper.MonitorRouteDailyStatMapper;
import com.terminal.common.domain.mapper.MonitorUserVisitLogMapper;
import com.terminal.common.domain.mapper.MonitorWebVitalMapper;
import com.terminal.monitor.service.MonitorAggregateService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MonitorAggregateServiceImpl implements MonitorAggregateService {

    private final MonitorUserVisitLogMapper visitMapper;
    private final MonitorWebVitalMapper vitalMapper;
    private final MonitorErrorMapper errorMapper;
    private final MonitorDailyStatMapper dailyStatMapper;
    private final MonitorRouteDailyStatMapper routeStatMapper;

    public MonitorAggregateServiceImpl(MonitorUserVisitLogMapper visitMapper, MonitorWebVitalMapper vitalMapper,
                                       MonitorErrorMapper errorMapper, MonitorDailyStatMapper dailyStatMapper,
                                       MonitorRouteDailyStatMapper routeStatMapper) {
        this.visitMapper = visitMapper;
        this.vitalMapper = vitalMapper;
        this.errorMapper = errorMapper;
        this.dailyStatMapper = dailyStatMapper;
        this.routeStatMapper = routeStatMapper;
    }

    /**
     * 重建指定日期的总体和页面维度聚合数据，保证重复执行结果一致。
     *
     * @param statDate 统计日期
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void aggregate(LocalDate statDate) {
        LocalDateTime start = statDate.atStartOfDay();
        LocalDateTime end = statDate.plusDays(1).atStartOfDay();
        List<MonitorUserVisitLogDO> visits = visitMapper.selectList(Wrappers.<MonitorUserVisitLogDO>lambdaQuery()
                .ge(MonitorUserVisitLogDO::getReportTime, start).lt(MonitorUserVisitLogDO::getReportTime, end));
        List<MonitorWebVitalDO> vitals = vitalMapper.selectList(Wrappers.<MonitorWebVitalDO>lambdaQuery()
                .ge(MonitorWebVitalDO::getReportTime, start).lt(MonitorWebVitalDO::getReportTime, end));
        List<MonitorErrorDO> errors = errorMapper.selectList(Wrappers.<MonitorErrorDO>lambdaQuery()
                .ge(MonitorErrorDO::getReportTime, start).lt(MonitorErrorDO::getReportTime, end));

        dailyStatMapper.delete(Wrappers.<MonitorDailyStatDO>lambdaQuery()
                .eq(MonitorDailyStatDO::getStatDate, statDate));
        routeStatMapper.delete(Wrappers.<MonitorRouteDailyStatDO>lambdaQuery()
                .eq(MonitorRouteDailyStatDO::getStatDate, statDate));

        List<MonitorDailyStatDO> dailyRows = buildDailyRows(statDate, visits, vitals, errors);
        List<MonitorRouteDailyStatDO> routeRows = buildRouteRows(statDate, visits, vitals, errors);
        if (!dailyRows.isEmpty()) {
            Db.saveBatch(dailyRows);
        }
        if (!routeRows.isEmpty()) {
            Db.saveBatch(routeRows);
        }
    }

    /**
     * 按应用汇总指定日期的访问、错误和性能总体指标。
     *
     * @param statDate 统计日期
     * @param visits 用户页面访问日志实体列表
     * @param vitals 页面性能指标实体列表
     * @param errors 前端错误日志实体列表
     * @return 监控每日总体统计实体列表
     */
    private List<MonitorDailyStatDO> buildDailyRows(LocalDate statDate, List<MonitorUserVisitLogDO> visits,
                                                    List<MonitorWebVitalDO> vitals, List<MonitorErrorDO> errors) {
        Set<String> groups = new LinkedHashSet<>();
        visits.forEach(item -> groups.add(item.getAppCode()));
        vitals.forEach(item -> groups.add(item.getAppCode()));
        errors.forEach(item -> groups.add(item.getAppCode()));
        LocalDateTime now = LocalDateTime.now();
        return groups.stream().map(appCode -> {
            List<MonitorUserVisitLogDO> groupVisits = visits.stream()
                    .filter(item -> Objects.equals(appCode, item.getAppCode())).collect(Collectors.toList());
            List<MonitorWebVitalDO> groupVitals = vitals.stream()
                    .filter(item -> Objects.equals(appCode, item.getAppCode())).collect(Collectors.toList());
            List<MonitorErrorDO> groupErrors = errors.stream()
                    .filter(item -> Objects.equals(appCode, item.getAppCode())).collect(Collectors.toList());
            return MonitorDailyStatDO.builder().statDate(statDate).appCode(appCode)
                    .pvCount((long) groupVisits.size())
                    .uvCount(distinct(groupVisits, MonitorUserVisitLogDO::getVisitorId))
                    .sessionCount(distinct(groupVisits, MonitorUserVisitLogDO::getSessionId))
                    .loginUserCount(distinct(groupVisits, MonitorUserVisitLogDO::getUserUuid))
                    .errorCount((long) groupErrors.size())
                    .errorUserCount(distinct(groupErrors, MonitorErrorDO::getVisitorId))
                    .fcpP75(p75(groupVitals, "FCP")).lcpP75(p75(groupVitals, "LCP"))
                    .inpP75(p75(groupVitals, "INP")).clsP75(p75(groupVitals, "CLS"))
                    .ttfbP75(p75(groupVitals, "TTFB")).createTime(now).updateTime(now).build();
        }).collect(Collectors.toList());
    }

    /**
     * 按应用和页面路径汇总指定日期的页面指标。
     *
     * @param statDate 统计日期
     * @param visits 用户页面访问日志实体列表
     * @param vitals 页面性能指标实体列表
     * @param errors 前端错误日志实体列表
     * @return 监控页面每日统计实体列表
     */
    private List<MonitorRouteDailyStatDO> buildRouteRows(LocalDate statDate, List<MonitorUserVisitLogDO> visits,
                                                         List<MonitorWebVitalDO> vitals, List<MonitorErrorDO> errors) {
        Map<String, List<MonitorUserVisitLogDO>> byRoute = visits.stream().collect(Collectors.groupingBy(item ->
                routeGroup(item.getAppCode(), item.getPagePath())));
        LocalDateTime now = LocalDateTime.now();
        List<MonitorRouteDailyStatDO> rows = new ArrayList<>();
        byRoute.forEach((key, routeVisits) -> {
            String[] parts = key.split("\\|", 2);
            List<MonitorWebVitalDO> routeVitals = vitals.stream()
                    .filter(item -> matchesRoute(item.getAppCode(), item.getPagePath(), parts))
                    .collect(Collectors.toList());
            long errorCount = errors.stream()
                    .filter(item -> matchesRoute(item.getAppCode(), item.getPagePath(), parts)).count();
            String title = routeVisits.stream().map(MonitorUserVisitLogDO::getPageTitle).filter(Objects::nonNull)
                    .findFirst().orElse(parts[1]);
            rows.add(MonitorRouteDailyStatDO.builder().statDate(statDate).appCode(parts[0])
                    .pagePath(parts[1]).pagePathHash(sha256(parts[1])).pageTitle(title)
                    .pvCount((long) routeVisits.size())
                    .uvCount(distinct(routeVisits, MonitorUserVisitLogDO::getVisitorId))
                    .errorCount(errorCount).lcpP75(p75(routeVitals, "LCP")).inpP75(p75(routeVitals, "INP"))
                    .clsP75(p75(routeVitals, "CLS")).createTime(now).updateTime(now).build());
        });
        return rows;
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
     * 使用最近秩法计算指定性能指标的 P75。
     *
     * @param vitals 页面性能指标实体列表
     * @param metricName 性能指标名称
     * @return 指定性能指标的第75百分位值
     */
    private BigDecimal p75(List<MonitorWebVitalDO> vitals, String metricName) {
        List<BigDecimal> values = vitals.stream().filter(item -> metricName.equals(item.getMetricName()))
                .map(MonitorWebVitalDO::getMetricValue).filter(Objects::nonNull).sorted().collect(Collectors.toList());
        if (values.isEmpty()) {
            return null;
        }
        int index = Math.max(0, (int) Math.ceil(values.size() * 0.75D) - 1);
        return values.get(index);
    }

    /**
     * 构造应用与页面路径组成的内存分组键。
     *
     * @param appCode 应用标识
     * @param pagePath 页面路径
     * @return 应用与页面路径组成的内存分组键
     */
    private String routeGroup(String appCode, String pagePath) {
        return appCode + "|" + pagePath;
    }

    /**
     * 判断原始事件是否属于指定页面分组。
     *
     * @param appCode 应用标识
     * @param pagePath 页面路径
     * @param parts 应用与页面路径分组信息
     * @return 事件是否属于指定页面分组
     */
    private boolean matchesRoute(String appCode, String pagePath, String[] parts) {
        return Objects.equals(appCode, parts[0]) && Objects.equals(pagePath, parts[1]);
    }

    /**
     * 计算页面路径指纹，支持固定长度唯一索引。
     *
     * @param value 待处理值
     * @return 页面路径指纹
     */
    private String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte item : digest) {
                result.append(String.format("%02x", item));
            }
            return result.toString();
        } catch (Exception e) {
            throw new IllegalStateException("无法计算页面路径指纹", e);
        }
    }
}
