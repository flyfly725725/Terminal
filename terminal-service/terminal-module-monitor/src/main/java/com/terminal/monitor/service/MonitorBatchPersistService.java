package com.terminal.monitor.service;

import com.terminal.monitor.model.command.MonitorBatchCommand;
import com.terminal.monitor.model.command.MonitorEventCommand;

import java.util.List;
import java.util.Map;

public interface MonitorBatchPersistService {
    /**
     * 批量持久化页面访问事件及其标题、用户快照。
     */
    void persistVisits(MonitorBatchCommand command, List<MonitorEventCommand> events,
                       Map<String, String> titles, Map<String, String> userNames);

    /**
     * 批量持久化 Web Vitals 事件。
     */
    void persistVitals(MonitorBatchCommand command, List<MonitorEventCommand> events);

    /**
     * 批量持久化前端错误事件。
     */
    void persistErrors(MonitorBatchCommand command, List<MonitorEventCommand> events);
}
