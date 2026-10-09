package com.terminal.monitor.service.impl;

import com.terminal.common.domain.entity.MonitorDailyStatDO;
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
import com.terminal.monitor.config.MonitorProperties;
import com.terminal.monitor.model.query.MonitorQuery;
import com.terminal.monitor.model.result.MonitorOverviewResult;
import com.terminal.monitor.model.result.MonitorTrafficResult;
import com.terminal.monitor.model.result.MonitorUptimeDashboardResult;
import com.terminal.monitor.model.result.MonitorVisitLocationResult;
import com.terminal.monitor.model.result.MonitorVisitHourlyResult;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MonitorQueryServiceImplTest {

    /**
     * 验证监控关闭时所有查询均返回空结果且不访问数据库。
     */
    @Test
    void shouldReturnEmptyResultsWithoutAccessingDatabaseWhenDisabled() {
        MonitorQueryServiceImpl service = new MonitorQueryServiceImpl(
                new MonitorProperties(), null, null, null, null, null, null);
        MonitorQuery query = MonitorQuery.builder().current(1L).size(20L).build();

        assertEquals(0L, service.findOverview(query).getPvCount());
        assertTrue(service.findTraffic(query).getTrends().isEmpty());
        assertTrue(service.findTraffic(query).getHourlyVisits().isEmpty());
        assertTrue(service.findPerformance(query).getSlowRoutes().isEmpty());
        assertTrue(service.findErrorPage(query).getData().isEmpty());
        assertTrue(service.findUptime(query).isEmpty());
        assertTrue(service.findVisitPage(query).getData().isEmpty());
        assertTrue(service.findVisitHourlyTrend(query).isEmpty());
        assertTrue(service.findVisitLocationStats(query).isEmpty());
    }

    /**
     * 验证跨天访问趋势保留日期差异，并补齐没有访问记录的小时。
     */
    @Test
    void shouldBuildVisitHourlyTrendAcrossMidnight() {
        MonitorProperties properties = new MonitorProperties();
        properties.setEnabled(true);
        MonitorUserVisitLogMapper visitMapper = mock(MonitorUserVisitLogMapper.class);
        MonitorQueryServiceImpl service = new MonitorQueryServiceImpl(properties, null, null, null, visitMapper,
                null, null);
        Map<String, Object> beforeMidnight = new HashMap<>();
        beforeMidnight.put("visit_hour", "2026-10-07 23:00:00");
        beforeMidnight.put("visit_count", 2L);
        Map<String, Object> afterMidnight = new HashMap<>();
        afterMidnight.put("visit_hour", "2026-10-08 01:00:00");
        afterMidnight.put("visit_count", 3L);
        when(visitMapper.selectMaps(any())).thenReturn(Arrays.asList(beforeMidnight, afterMidnight));

        MonitorQuery query = MonitorQuery.builder().startTime(LocalDateTime.of(2026, 10, 7, 23, 20))
                .endTime(LocalDateTime.of(2026, 10, 8, 1, 10)).build();
        List<MonitorVisitHourlyResult> result = service.findVisitHourlyTrend(query);

        assertEquals(3, result.size());
        assertEquals(LocalDateTime.of(2026, 10, 7, 23, 0), result.get(0).getTime());
        assertEquals(2L, result.get(0).getVisitCount());
        assertEquals(0L, result.get(1).getVisitCount());
        assertEquals(3L, result.get(2).getVisitCount());
    }

    /**
     * 验证按天查询时结束日期的最后一小时被包含，次日零点不出现在趋势中。
     */
    @Test
    void shouldIncludeEntireLastDayWithoutAddingNextDayBucket() {
        MonitorProperties properties = new MonitorProperties();
        properties.setEnabled(true);
        MonitorUserVisitLogMapper visitMapper = mock(MonitorUserVisitLogMapper.class);
        MonitorQueryServiceImpl service = new MonitorQueryServiceImpl(properties, null, null, null, visitMapper,
                null, null);
        Map<String, Object> lastHour = new HashMap<>();
        lastHour.put("visit_hour", "2026-10-03 23:00:00");
        lastHour.put("visit_count", 1L);
        when(visitMapper.selectMaps(any())).thenReturn(Collections.singletonList(lastHour));

        MonitorQuery query = MonitorQuery.builder().startTime(LocalDateTime.of(2026, 10, 1, 0, 0))
                .endTime(LocalDateTime.of(2026, 10, 4, 0, 0)).build();
        List<MonitorVisitHourlyResult> result = service.findVisitHourlyTrend(query);

        assertEquals(72, result.size());
        assertEquals(LocalDateTime.of(2026, 10, 3, 23, 0), result.get(71).getTime());
        assertEquals(1L, result.get(71).getVisitCount());
    }

    /**
     * 验证访问归属地统计按访问量倒序返回聚合结果。
     */
    @Test
    void shouldGroupVisitLocationsByCount() {
        MonitorProperties properties = new MonitorProperties();
        properties.setEnabled(true);
        MonitorUserVisitLogMapper visitMapper = mock(MonitorUserVisitLogMapper.class);
        MonitorQueryServiceImpl service = new MonitorQueryServiceImpl(properties, null, null, null, visitMapper,
                null, null);
        Map<String, Object> shanghai = new HashMap<>();
        shanghai.put("location", "上海");
        shanghai.put("visit_count", 3L);
        Map<String, Object> unknown = new HashMap<>();
        unknown.put("location", null);
        unknown.put("visit_count", 1L);
        when(visitMapper.selectMaps(any())).thenReturn(Arrays.asList(shanghai, unknown));

        List<MonitorVisitLocationResult> result = service.findVisitLocationStats(MonitorQuery.builder().build());

        assertEquals(2, result.size());
        assertEquals("上海", result.get(0).getLocation());
        assertEquals(3L, result.get(0).getVisitCount());
        assertEquals("未知", result.get(1).getLocation());
        assertEquals(1L, result.get(1).getVisitCount());
    }

    /**
     * 验证可用性页面能够返回日状态、响应趋势和故障记录。
     */
    @Test
    void shouldBuildUptimeDashboardData() {
        MonitorProperties properties = new MonitorProperties();
        properties.setEnabled(true);
        MonitorHeartbeatMapper heartbeatMapper = mock(MonitorHeartbeatMapper.class);
        MonitorQueryServiceImpl service = new MonitorQueryServiceImpl(properties, null, null, null, null, null,
                heartbeatMapper);
        LocalDate today = LocalDate.now();
        when(heartbeatMapper.selectList(any())).thenReturn(Arrays.asList(
                MonitorHeartbeatDO.builder().id(1L).targetCode("WEB").targetUrl("https://example.com")
                        .isUp(true).statusCode(200).responseTimeMs(100).sslExpireTime(today.minusDays(30).atStartOfDay())
                        .checkTime(today.atTime(10, 15)).build(),
                MonitorHeartbeatDO.builder().id(2L).targetCode("WEB").targetUrl("https://example.com")
                        .isUp(false).statusCode(503).responseTimeMs(800).sslExpireTime(today.plusDays(20).atStartOfDay())
                        .errorMessage("服务不可用")
                        .checkTime(today.atTime(11, 15)).build()));

        MonitorUptimeDashboardResult result = service.findUptimeDashboard(MonitorQuery.builder()
                .startTime(today.atStartOfDay()).endTime(today.plusDays(1).atStartOfDay()).build());

        assertEquals(new BigDecimal("50.00"), result.getUptimeRate());
        assertEquals(1, result.getDailyStatus().size());
        assertEquals("down", result.getDailyStatus().get(0).getStatus());
        assertEquals(2, result.getResponseTrend().size());
        assertEquals(1, result.getFailureRecords().size());
        assertEquals("WEB", result.getFailureRecords().get(0).getTargetCode());
        assertEquals(1, result.getTargets().size());
        assertEquals(today.plusDays(20).atStartOfDay(), result.getSslExpireTime());
    }

    /**
     * 验证当天概览直接使用原始数据而不访问日聚合表。
     */
    @Test
    void shouldQueryRawDataForToday() {
        MonitorProperties properties = new MonitorProperties();
        properties.setEnabled(true);
        MonitorDailyStatMapper dailyStatMapper = mock(MonitorDailyStatMapper.class);
        MonitorRouteDailyStatMapper routeStatMapper = mock(MonitorRouteDailyStatMapper.class);
        MonitorErrorMapper errorMapper = mock(MonitorErrorMapper.class);
        MonitorUserVisitLogMapper visitMapper = mock(MonitorUserVisitLogMapper.class);
        MonitorWebVitalMapper vitalMapper = mock(MonitorWebVitalMapper.class);
        MonitorHeartbeatMapper heartbeatMapper = mock(MonitorHeartbeatMapper.class);
        MonitorQueryServiceImpl service = new MonitorQueryServiceImpl(properties, dailyStatMapper, routeStatMapper,
                errorMapper, visitMapper, vitalMapper, heartbeatMapper);

        when(visitMapper.selectList(any())).thenReturn(Collections.singletonList(MonitorUserVisitLogDO.builder()
                .visitorId("visitor-1").sessionId("session-1").userUuid("user-1").build()));
        when(errorMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(vitalMapper.selectList(any())).thenReturn(Collections.singletonList(MonitorWebVitalDO.builder()
                .metricName("LCP").metricValue(new BigDecimal("1200")).build()));
        when(heartbeatMapper.selectList(any())).thenReturn(Collections.emptyList());
        LocalDate today = LocalDate.now();
        MonitorQuery query = MonitorQuery.builder().startTime(today.atStartOfDay())
                .endTime(today.plusDays(1).atStartOfDay()).build();

        MonitorOverviewResult result = service.findOverview(query);

        assertEquals(1L, result.getPvCount());
        assertEquals(1L, result.getUvCount());
        assertEquals(new BigDecimal("1200"), result.getLcpP75());
        verifyNoInteractions(dailyStatMapper, routeStatMapper);
    }

    /**
     * 验证当天流量分析能够按服务端接收时间生成 24 个小时访问量桶。
     */
    @Test
    void shouldBuildHourlyTrafficForToday() {
        MonitorProperties properties = new MonitorProperties();
        properties.setEnabled(true);
        MonitorDailyStatMapper dailyStatMapper = mock(MonitorDailyStatMapper.class);
        MonitorRouteDailyStatMapper routeStatMapper = mock(MonitorRouteDailyStatMapper.class);
        MonitorErrorMapper errorMapper = mock(MonitorErrorMapper.class);
        MonitorUserVisitLogMapper visitMapper = mock(MonitorUserVisitLogMapper.class);
        MonitorWebVitalMapper vitalMapper = mock(MonitorWebVitalMapper.class);
        MonitorHeartbeatMapper heartbeatMapper = mock(MonitorHeartbeatMapper.class);
        MonitorQueryServiceImpl service = new MonitorQueryServiceImpl(properties, dailyStatMapper, routeStatMapper,
                errorMapper, visitMapper, vitalMapper, heartbeatMapper);

        LocalDate today = LocalDate.now();
        when(visitMapper.selectList(any())).thenReturn(Arrays.asList(
                MonitorUserVisitLogDO.builder().pagePath("/").visitorId("visitor-1")
                        .reportTime(LocalDateTime.of(today, java.time.LocalTime.of(8, 15))).build(),
                MonitorUserVisitLogDO.builder().pagePath("/article/1").visitorId("visitor-2")
                        .reportTime(LocalDateTime.of(today, java.time.LocalTime.of(8, 45))).build(),
                MonitorUserVisitLogDO.builder().pagePath("/").visitorId("visitor-1")
                        .reportTime(LocalDateTime.of(today, java.time.LocalTime.of(18, 5))).build()));
        when(errorMapper.selectList(any())).thenReturn(Collections.emptyList());
        MonitorQuery query = MonitorQuery.builder().startTime(today.atStartOfDay())
                .endTime(today.plusDays(1).atStartOfDay().minusNanos(1)).build();

        MonitorTrafficResult result = service.findTraffic(query);

        assertEquals(24, result.getHourlyVisits().size());
        assertEquals(2L, result.getHourlyVisits().get(8).getPvCount());
        assertEquals(1L, result.getHourlyVisits().get(18).getPvCount());
        assertEquals(0L, result.getHourlyVisits().get(9).getPvCount());
    }

    /**
     * 验证日聚合表没有数据时，跨天流量查询会回退到原始访问日志并按日期生成趋势。
     */
    @Test
    void shouldFallbackToRawTrafficWhenHistoricalAggregatesAreMissing() {
        MonitorProperties properties = new MonitorProperties();
        properties.setEnabled(true);
        MonitorDailyStatMapper dailyStatMapper = mock(MonitorDailyStatMapper.class);
        MonitorRouteDailyStatMapper routeStatMapper = mock(MonitorRouteDailyStatMapper.class);
        MonitorErrorMapper errorMapper = mock(MonitorErrorMapper.class);
        MonitorUserVisitLogMapper visitMapper = mock(MonitorUserVisitLogMapper.class);
        MonitorWebVitalMapper vitalMapper = mock(MonitorWebVitalMapper.class);
        MonitorHeartbeatMapper heartbeatMapper = mock(MonitorHeartbeatMapper.class);
        MonitorQueryServiceImpl service = new MonitorQueryServiceImpl(properties, dailyStatMapper, routeStatMapper,
                errorMapper, visitMapper, vitalMapper, heartbeatMapper);

        LocalDate startDate = LocalDate.now().minusDays(3);
        when(dailyStatMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(routeStatMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(errorMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(visitMapper.selectList(any())).thenReturn(Arrays.asList(
                MonitorUserVisitLogDO.builder().pagePath("/first").pageTitle("首个页面").visitorId("visitor-1")
                        .sessionId("session-1").reportTime(startDate.atTime(10, 0)).build(),
                MonitorUserVisitLogDO.builder().pagePath("/second").pageTitle("第二个页面").visitorId("visitor-2")
                        .sessionId("session-2").reportTime(startDate.plusDays(1).atTime(11, 0)).build()));

        MonitorQuery query = MonitorQuery.builder().startTime(startDate.atStartOfDay())
                .endTime(LocalDate.now().atStartOfDay()).build();

        MonitorTrafficResult result = service.findTraffic(query);

        assertEquals(2, result.getTrends().size());
        assertEquals(startDate, result.getTrends().get(0).getDate());
        assertEquals(2, result.getTopRoutes().size());
        assertTrue(result.getTopRoutes().stream().anyMatch(item -> "/first".equals(item.getPagePath())));
    }

    /**
     * 验证包含当天的跨天查询使用原始数据，避免日聚合结果遗漏当天访问。
     */
    @Test
    void shouldUseRawTrafficWhenRangeIncludesToday() {
        MonitorProperties properties = new MonitorProperties();
        properties.setEnabled(true);
        MonitorDailyStatMapper dailyStatMapper = mock(MonitorDailyStatMapper.class);
        MonitorRouteDailyStatMapper routeStatMapper = mock(MonitorRouteDailyStatMapper.class);
        MonitorErrorMapper errorMapper = mock(MonitorErrorMapper.class);
        MonitorUserVisitLogMapper visitMapper = mock(MonitorUserVisitLogMapper.class);
        MonitorWebVitalMapper vitalMapper = mock(MonitorWebVitalMapper.class);
        MonitorHeartbeatMapper heartbeatMapper = mock(MonitorHeartbeatMapper.class);
        MonitorQueryServiceImpl service = new MonitorQueryServiceImpl(properties, dailyStatMapper, routeStatMapper,
                errorMapper, visitMapper, vitalMapper, heartbeatMapper);

        LocalDate today = LocalDate.now();
        when(dailyStatMapper.selectList(any())).thenReturn(Collections.singletonList(
                MonitorDailyStatDO.builder().statDate(today.minusDays(1)).pvCount(99L).build()));
        when(routeStatMapper.selectList(any())).thenReturn(Collections.singletonList(
                MonitorRouteDailyStatDO.builder().statDate(today.minusDays(1)).pagePath("/aggregate")
                        .pvCount(99L).build()));
        when(errorMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(visitMapper.selectList(any())).thenReturn(Collections.singletonList(
                MonitorUserVisitLogDO.builder().pagePath("/today").pageTitle("当天页面").visitorId("visitor-1")
                        .sessionId("session-1").reportTime(LocalDateTime.now()).build()));

        MonitorQuery query = MonitorQuery.builder().startTime(today.minusDays(1).atStartOfDay())
                .endTime(LocalDateTime.now()).build();

        MonitorTrafficResult result = service.findTraffic(query);

        assertEquals(1, result.getTrends().size());
        assertEquals(today, result.getTrends().get(0).getDate());
        assertEquals("/today", result.getTopRoutes().get(0).getPagePath());
    }
}
