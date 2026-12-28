package com.terminal.web.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.IpUtil;
import com.terminal.common.utils.Result;
import com.terminal.monitor.model.command.MonitorBatchCommand;
import com.terminal.monitor.model.command.MonitorEventCommand;
import com.terminal.monitor.model.command.MonitorRequestContext;
import com.terminal.monitor.service.MonitorIngestService;
import com.terminal.web.config.MonitorReportProperties;
import com.terminal.web.model.vo.monitor.MonitorBatchReportReqVO;
import com.terminal.web.model.vo.monitor.MonitorBatchReportRspVO;
import com.terminal.web.model.vo.monitor.MonitorEventReqVO;
import com.terminal.web.service.MonitorReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MonitorReportServiceImpl implements MonitorReportService {

    private final MonitorIngestService monitorIngestService;
    private final MonitorReportProperties reportProperties;

    public MonitorReportServiceImpl(MonitorIngestService monitorIngestService,
                                    MonitorReportProperties reportProperties) {
        this.monitorIngestService = monitorIngestService;
        this.reportProperties = reportProperties;
    }

    /**
     * 校验上报来源并将请求转换为内部异步采集命令。
     *
     * @param reqVO 监控批量上报请求
     * @param request HTTP请求
     * @return 响应参数工具类
     */
    @Override
    public Result reportBatch(MonitorBatchReportReqVO reqVO, HttpServletRequest request) {
        validateOrigin(request);
        MonitorBatchCommand command = MonitorBatchCommand.builder()
                .appCode(reqVO.getAppCode()).sdkVersion(reqVO.getSdkVersion())
                .releaseVersion(reqVO.getReleaseVersion()).sentAt(reqVO.getSentAt())
                .events(toCommands(reqVO.getEvents()))
                .context(MonitorRequestContext.builder().ipAddress(IpUtil.getIpAddress(request))
                        .userAgent(truncate(request.getHeader("User-Agent"), 512))
                        .userUuid(StpUtil.isLogin() ? StpUtil.getLoginIdAsString() : null)
                        .reportTime(LocalDateTime.now()).build()).build();
        int accepted = monitorIngestService.ingest(command);
        return Result.success(MonitorBatchReportRspVO.builder().accepted(accepted).build());
    }

    /**
     * 批量转换前端事件请求对象。
     *
     * @param events 监控事件上报请求列表
     * @return 监控事件采集命令列表
     */
    private List<MonitorEventCommand> toCommands(List<MonitorEventReqVO> events) {
        return events.stream().map(this::toCommand).collect(Collectors.toList());
    }

    /**
     * 将单个前端事件复制为内部采集命令。
     *
     * @param reqVO 监控事件上报请求
     * @return 监控事件采集命令
     */
    private MonitorEventCommand toCommand(MonitorEventReqVO reqVO) {
        MonitorEventCommand command = new MonitorEventCommand();
        BeanUtils.copyProperties(reqVO, command);
        return command;
    }

    /**
     * 校验 Origin 或 Referer，拒绝非受信站点的监控上报。
     *
     * @param request HTTP请求
     */
    private void validateOrigin(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        String referer = request.getHeader("Referer");
        if (origin == null && referer == null) {
            return;
        }
        String source = origin != null ? origin : referer;
        if (reportProperties.getAllowedOrigins().stream().filter(Objects::nonNull)
                .flatMap(allowed -> Arrays.stream(allowed.split(",")))
                .map(String::trim).anyMatch(allowed -> sameOrigin(source, allowed))
                || sameRequestOrigin(source, request)) {
            return;
        }
        log.warn("拒绝非受信来源的监控上报, source: {}, allowedOrigins: {}, requestOrigin: {}://{}:{}, ip: {}",
                source, reportProperties.getAllowedOrigins(), request.getScheme(), request.getServerName(),
                request.getServerPort(), request.getRemoteAddr());
        throw new BizException(ResultCodeEnum.FORBIDDEN);
    }

    /**
     * 判断来源是否与当前请求服务器同源。
     *
     * @param source 请求来源地址
     * @param request HTTP请求
     * @return 来源是否与当前请求服务器同源
     */
    private boolean sameRequestOrigin(String source, HttpServletRequest request) {
        try {
            URI uri = URI.create(source);
            return sameOrigin(uri, request.getScheme(), request.getServerName(), request.getServerPort());
        } catch (Exception ignored) {
            return false;
        }
    }

    /**
     * 判断来源是否匹配配置的受信来源。
     *
     * @param source 请求来源地址
     * @param allowed 受信来源地址
     * @return 来源是否满足同源条件
     */
    private boolean sameOrigin(String source, String allowed) {
        if (allowed == null || allowed.isBlank()) {
            return false;
        }
        try {
            URI allowedUri = URI.create(allowed);
            return sameOrigin(URI.create(source), allowedUri.getScheme(), allowedUri.getHost(),
                    effectivePort(allowedUri));
        } catch (Exception ignored) {
            return false;
        }
    }

    /**
     * 按协议、主机和有效端口执行同源比较。
     *
     * @param source 请求来源地址
     * @param scheme 协议
     * @param host 主机名
     * @param port 端口
     * @return 来源是否满足同源条件
     */
    private boolean sameOrigin(URI source, String scheme, String host, int port) {
        if (source.getHost() == null || host == null || !isHttpScheme(source.getScheme()) || !isHttpScheme(scheme)) {
            return false;
        }
        return scheme.equalsIgnoreCase(source.getScheme()) && host.equalsIgnoreCase(source.getHost())
                && port == effectivePort(source);
    }

    /**
     * 获取 URI 显式端口或协议默认端口。
     *
     * @param uri URI地址
     * @return 显式端口或协议默认端口
     */
    private int effectivePort(URI uri) {
        return uri.getPort() < 0 ? defaultPort(uri.getScheme()) : uri.getPort();
    }

    /**
     * 限制来源协议为 HTTP 或 HTTPS。
     *
     * @param scheme 协议
     * @return 是否为HTTP或HTTPS协议
     */
    private boolean isHttpScheme(String scheme) {
        return "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
    }

    /**
     * 返回 HTTP 协议族的默认端口。
     *
     * @param scheme 协议
     * @return 协议默认端口
     */
    private int defaultPort(String scheme) {
        return "https".equalsIgnoreCase(scheme) ? 443 : 80;
    }

    /**
     * 按数据库字段上限截断请求头文本。
     *
     * @param value 待处理值
     * @param maxLength 最大字符数
     * @return 按请求头容量截断后的文本
     */
    private String truncate(String value, int maxLength) {
        return value == null || value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
