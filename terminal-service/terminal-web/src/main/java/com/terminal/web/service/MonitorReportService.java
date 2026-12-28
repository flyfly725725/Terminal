package com.terminal.web.service;

import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.monitor.MonitorBatchReportReqVO;

import jakarta.servlet.http.HttpServletRequest;

public interface MonitorReportService {
    /**
     * 接收并处理一批前端监控事件。
     *
     * @param reqVO 监控批量上报请求
     * @param request HTTP请求
     * @return 响应参数工具类
     */
    Result reportBatch(MonitorBatchReportReqVO reqVO, HttpServletRequest request);
}
