package com.terminal.monitor.service.impl;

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
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;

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
        assertTrue(service.findPerformance(query).getSlowRoutes().isEmpty());
        assertTrue(service.findErrorPage(query).getData().isEmpty());
        assertTrue(service.findUptime(query).isEmpty());
        assertTrue(service.findVisitPage(query).getData().isEmpty());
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
                .endTime(today.plusDays(1).atStartOfDay().minusNanos(1)).build();

        MonitorOverviewResult result = service.findOverview(query);

        assertEquals(1L, result.getPvCount());
        assertEquals(1L, result.getUvCount());
        assertEquals(new BigDecimal("1200"), result.getLcpP75());
        verifyNoInteractions(dailyStatMapper, routeStatMapper);
    }
}
