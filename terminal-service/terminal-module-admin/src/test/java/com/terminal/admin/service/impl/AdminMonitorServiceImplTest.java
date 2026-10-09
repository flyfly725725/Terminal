package com.terminal.admin.service.impl;

import com.terminal.admin.model.vo.monitor.FindMonitorReqVO;
import com.terminal.common.utils.PageResult;
import com.terminal.monitor.model.result.MonitorVisitResult;
import com.terminal.monitor.service.IpLocationService;
import com.terminal.monitor.service.MonitorQueryService;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminMonitorServiceImplTest {

    /**
     * 验证访问明细返回浏览器类型，并将历史英文归属地重新解析为中文。
     */
    @Test
    void shouldEnrichVisitPageWithBrowserAndChineseLocation() {
        MonitorQueryService queryService = mock(MonitorQueryService.class);
        IpLocationService locationService = mock(IpLocationService.class);
        MonitorVisitResult safari = MonitorVisitResult.builder().ipAddress("8.8.8.8")
                .location("United States / California")
                .userAgent("Mozilla/5.0 (iPhone) AppleWebKit/605.1.15 Version/17.0 Mobile Safari/604.1")
                .build();
        MonitorVisitResult wechat = MonitorVisitResult.builder().ipAddress("8.8.8.8")
                .location("United States / California")
                .userAgent("Mozilla/5.0 AppleWebKit/605.1.15 Mobile Safari/604.1 MicroMessenger/8.0")
                .build();
        when(queryService.findVisitPage(any())).thenReturn(PageResult.success(2, 1, 10,
                Arrays.asList(safari, wechat)));
        when(locationService.resolve("8.8.8.8")).thenReturn("美国 / 加利福尼亚州");

        PageResult<MonitorVisitResult> result = new AdminMonitorServiceImpl(queryService, locationService)
                .findMonitorVisitPage(new FindMonitorReqVO());

        assertEquals("Safari", result.getData().get(0).getBrowserType());
        assertEquals("微信内置浏览器", result.getData().get(1).getBrowserType());
        assertEquals("美国 / 加利福尼亚州", result.getData().get(0).getLocation());
        assertEquals("美国 / 加利福尼亚州", result.getData().get(1).getLocation());
    }
}
