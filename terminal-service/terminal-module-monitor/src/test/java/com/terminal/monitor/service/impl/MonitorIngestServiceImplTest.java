package com.terminal.monitor.service.impl;

import com.terminal.common.exception.BizException;
import com.terminal.monitor.config.MonitorProperties;
import com.terminal.monitor.model.command.MonitorBatchCommand;
import com.terminal.monitor.model.command.MonitorEventCommand;
import com.terminal.monitor.model.command.MonitorRequestContext;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class MonitorIngestServiceImplTest {

    /**
     * 验证监控关闭时不会发布异步事件。
     */
    @Test
    void shouldNotPublishWhenDisabled() {
        MonitorProperties properties = new MonitorProperties();
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        MonitorIngestServiceImpl service = new MonitorIngestServiceImpl(properties,
                new MonitorDataSanitizerImpl(), publisher);

        assertEquals(0, service.ingest(new MonitorBatchCommand()));
        verifyNoInteractions(publisher);
    }

    /**
     * 验证非法 UUID 事件会被采集入口拒绝。
     */
    @Test
    void shouldRejectInvalidUuid() {
        MonitorProperties properties = new MonitorProperties();
        properties.setEnabled(true);
        MonitorIngestServiceImpl service = new MonitorIngestServiceImpl(properties,
                new MonitorDataSanitizerImpl(), mock(ApplicationEventPublisher.class));
        MonitorEventCommand event = MonitorEventCommand.builder().eventId("invalid")
                .sessionId("15465715-f3b3-4467-b33b-c71576985b21")
                .visitorId("618a8532-98cc-42a7-b80b-700763309a34").type("PAGE_VIEW")
                .pagePath("/").pageViewId("5891813a-d16d-44e3-832a-8ed813a791d9").pageType("HOME").build();
        MonitorBatchCommand command = MonitorBatchCommand.builder().appCode("TERMINAL_WEB")
                .events(Collections.singletonList(event))
                .context(MonitorRequestContext.builder().reportTime(LocalDateTime.now()).build()).build();

        assertThrows(BizException.class, () -> service.ingest(command));
    }
}
