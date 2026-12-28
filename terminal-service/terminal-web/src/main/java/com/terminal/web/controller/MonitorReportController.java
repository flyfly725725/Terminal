package com.terminal.web.controller;

import com.terminal.common.aspect.ApiOperationLog;
import com.terminal.common.aspect.RateLimiter;
import com.terminal.common.utils.Result;
import com.terminal.web.model.vo.monitor.MonitorBatchReportReqVO;
import com.terminal.web.service.MonitorReportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/monitor/report")
@Tag(name = "前端监控上报")
public class MonitorReportController {

    private final MonitorReportService monitorReportService;

    public MonitorReportController(MonitorReportService monitorReportService) {
        this.monitorReportService = monitorReportService;
    }

    /**
     * 接收前端批量监控上报并返回已受理事件数。
     *
     * @param reqVO 监控批量上报请求
     * @param request HTTP请求
     * @return 响应参数工具类
     */
    @PostMapping("/batch")
    @Operation(summary = "批量上报前端监控事件")
    @ApiOperationLog(description = "批量上报前端监控事件")
    @RateLimiter(key = "monitor:report:batch", time = 60, count = 120, failOpen = true)
    public Result reportBatch(@RequestBody @Validated MonitorBatchReportReqVO reqVO, HttpServletRequest request) {
        return monitorReportService.reportBatch(reqVO, request);
    }
}
