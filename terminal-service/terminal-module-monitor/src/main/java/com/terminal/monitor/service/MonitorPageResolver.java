package com.terminal.monitor.service;

import com.terminal.monitor.model.command.MonitorEventCommand;

import java.util.List;
import java.util.Map;

public interface MonitorPageResolver {
    /**
     * 批量解析访问事件关联内容的权威页面标题。
     *
     * @param events 监控事件采集命令列表
     * @return 批量解析访问事件关联内容的权威页面标题映射
     */
    Map<String, String> resolveTitles(List<MonitorEventCommand> events);

    /**
     * 从批量解析结果中选择单个事件的页面标题。
     *
     * @param event 监控事件采集命令
     * @param resolvedTitles 已解析的页面标题映射
     * @return 事件关联的页面标题
     */
    String resolveTitle(MonitorEventCommand event, Map<String, String> resolvedTitles);
}
