package com.terminal.monitor.service;

import com.terminal.monitor.model.command.MonitorBatchCommand;

public interface MonitorIngestService {
    /**
     * 校验并接收一批前端监控事件，返回成功进入异步处理的数量。
     *
     * @param command 监控批次采集命令
     * @return 已进入异步处理的事件数量
     */
    int ingest(MonitorBatchCommand command);
}
