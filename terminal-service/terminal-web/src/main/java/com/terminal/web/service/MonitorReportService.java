package com.terminal.web.service;

import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.monitor.MonitorBatchReportReqVO;

import javax.servlet.http.HttpServletRequest;

public interface MonitorReportService {
    /**
     * 接收并处理一批前端监控事件。
     */
    Result reportBatch(MonitorBatchReportReqVO reqVO, HttpServletRequest request);
}
