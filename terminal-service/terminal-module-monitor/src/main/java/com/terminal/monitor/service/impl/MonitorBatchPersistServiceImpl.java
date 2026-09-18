package com.terminal.monitor.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.terminal.common.domain.entity.MonitorErrorDO;
import com.terminal.common.domain.entity.MonitorUserVisitLogDO;
import com.terminal.common.domain.entity.MonitorWebVitalDO;
import com.terminal.common.domain.mapper.MonitorErrorMapper;
import com.terminal.common.domain.mapper.MonitorUserVisitLogMapper;
import com.terminal.common.domain.mapper.MonitorWebVitalMapper;
import com.terminal.monitor.model.command.MonitorBatchCommand;
import com.terminal.monitor.model.command.MonitorEventCommand;
import com.terminal.monitor.service.IpLocationService;
import com.terminal.monitor.service.MonitorBatchPersistService;
import com.terminal.monitor.service.MonitorPageResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MonitorBatchPersistServiceImpl implements MonitorBatchPersistService {

    private final MonitorUserVisitLogMapper visitMapper;
    private final MonitorWebVitalMapper vitalMapper;
    private final MonitorErrorMapper errorMapper;
    private final MonitorPageResolver pageResolver;
    private final IpLocationService ipLocationService;

    public MonitorBatchPersistServiceImpl(MonitorUserVisitLogMapper visitMapper, MonitorWebVitalMapper vitalMapper,
                                          MonitorErrorMapper errorMapper, MonitorPageResolver pageResolver,
                                          IpLocationService ipLocationService) {
        this.visitMapper = visitMapper;
        this.vitalMapper = vitalMapper;
        this.errorMapper = errorMapper;
        this.pageResolver = pageResolver;
        this.ipLocationService = ipLocationService;
    }

    /**
     * 对事件标识去重后批量保存页面访问数据。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void persistVisits(MonitorBatchCommand command, List<MonitorEventCommand> events,
                              Map<String, String> titles, Map<String, String> nickNames) {
        Set<String> existingIds = existingVisitIds(command, events);
        Set<String> currentIds = new HashSet<>();
        String userUuid = command.getContext().getUserUuid();
        List<MonitorUserVisitLogDO> rows = events.stream().filter(event -> !existingIds.contains(event.getEventId())
                        && currentIds.add(event.getEventId()))
                .map(event -> MonitorUserVisitLogDO.builder()
                        .eventId(event.getEventId()).pageViewId(event.getPageViewId())
                        .appCode(command.getAppCode()).releaseVersion(command.getReleaseVersion())
                        .sdkVersion(command.getSdkVersion())
                        .visitorId(event.getVisitorId()).sessionId(event.getSessionId()).userUuid(userUuid)
                        .nickName(nickNames.get(userUuid)).pageType(event.getPageType()).contentId(event.getContentId())
                        .pagePath(event.getPagePath()).pageTitle(pageResolver.resolveTitle(event, titles))
                        .referrerPath(event.getReferrerPath()).ipAddress(command.getContext().getIpAddress())
                        .location(ipLocationService.resolve(command.getContext().getIpAddress()))
                        .userAgent(command.getContext().getUserAgent())
                        .isBot(isBot(command.getContext().getUserAgent()))
                        .clientTime(clientTime(event)).clientTimeUntrusted(isClientTimeUntrusted(command, event))
                        .reportTime(command.getContext().getReportTime()).createTime(LocalDateTime.now()).build())
                .collect(Collectors.toList());
        if (!rows.isEmpty()) {
            Db.saveBatch(rows);
        }
    }

    /**
     * 对事件标识去重后批量保存 Web Vitals 数据。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void persistVitals(MonitorBatchCommand command, List<MonitorEventCommand> events) {
        Set<String> existingIds = existingVitalIds(command, events);
        Set<String> currentIds = new HashSet<>();
        List<MonitorWebVitalDO> rows = events.stream().filter(event -> !existingIds.contains(event.getEventId())
                        && currentIds.add(event.getEventId()))
                .map(event -> MonitorWebVitalDO.builder()
                        .eventId(event.getEventId()).pageViewId(event.getPageViewId())
                        .appCode(command.getAppCode()).releaseVersion(command.getReleaseVersion())
                        .sessionId(event.getSessionId())
                        .visitorId(event.getVisitorId()).pagePath(event.getPagePath())
                        .metricName(event.getMetricName()).metricValue(event.getMetricValue())
                        .metricRating(event.getMetricRating())
                        .navigationType(event.getNavigationType() == null ? "HARD" : event.getNavigationType())
                        .clientTime(clientTime(event)).reportTime(command.getContext().getReportTime())
                        .createTime(LocalDateTime.now()).build()).collect(Collectors.toList());
        if (!rows.isEmpty()) {
            Db.saveBatch(rows);
        }
    }

    /**
     * 对事件标识去重并生成错误指纹后批量保存错误数据。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void persistErrors(MonitorBatchCommand command, List<MonitorEventCommand> events) {
        Set<String> existingIds = existingErrorIds(command, events);
        Set<String> currentIds = new HashSet<>();
        List<MonitorErrorDO> rows = events.stream().filter(event -> !existingIds.contains(event.getEventId())
                        && currentIds.add(event.getEventId()))
                .map(event -> MonitorErrorDO.builder()
                        .eventId(event.getEventId()).pageViewId(event.getPageViewId())
                        .appCode(command.getAppCode()).releaseVersion(command.getReleaseVersion())
                        .sessionId(event.getSessionId())
                        .visitorId(event.getVisitorId()).userUuid(command.getContext().getUserUuid())
                        .fingerprint(fingerprint(event, command.getReleaseVersion())).errorType(event.getErrorType())
                        .message(event.getMessage()).stackTrace(event.getStack()).pagePath(event.getPagePath())
                        .sourceUrl(event.getSourceUrl()).resourceUrl(event.getResourceUrl())
                        .resourceType(event.getResourceType()).componentName(event.getComponentName())
                        .lifecycleHook(event.getLifecycleHook()).lineNumber(event.getLineNumber())
                        .columnNumber(event.getColumnNumber()).requestMethod(event.getRequestMethod())
                        .requestPath(event.getRequestPath()).httpStatus(event.getHttpStatus())
                        .ipAddress(command.getContext().getIpAddress()).userAgent(command.getContext().getUserAgent())
                        .clientTime(clientTime(event)).reportTime(command.getContext().getReportTime())
                        .createTime(LocalDateTime.now()).build()).collect(Collectors.toList());
        if (!rows.isEmpty()) {
            Db.saveBatch(rows);
        }
    }

    /**
     * 查询当前访问批次中已经落库的事件标识。
     */
    private Set<String> existingVisitIds(MonitorBatchCommand command, List<MonitorEventCommand> events) {
        return new HashSet<>(visitMapper.selectList(Wrappers.<MonitorUserVisitLogDO>lambdaQuery()
                        .select(MonitorUserVisitLogDO::getEventId)
                        .eq(MonitorUserVisitLogDO::getAppCode, command.getAppCode())
                        .in(MonitorUserVisitLogDO::getEventId, eventIds(events))).stream()
                .map(MonitorUserVisitLogDO::getEventId).collect(Collectors.toSet()));
    }

    /**
     * 查询当前性能批次中已经落库的事件标识。
     */
    private Set<String> existingVitalIds(MonitorBatchCommand command, List<MonitorEventCommand> events) {
        return new HashSet<>(vitalMapper.selectList(Wrappers.<MonitorWebVitalDO>lambdaQuery()
                        .select(MonitorWebVitalDO::getEventId).eq(MonitorWebVitalDO::getAppCode, command.getAppCode())
                        .in(MonitorWebVitalDO::getEventId, eventIds(events))).stream()
                .map(MonitorWebVitalDO::getEventId).collect(Collectors.toSet()));
    }

    /**
     * 查询当前错误批次中已经落库的事件标识。
     */
    private Set<String> existingErrorIds(MonitorBatchCommand command, List<MonitorEventCommand> events) {
        return new HashSet<>(errorMapper.selectList(Wrappers.<MonitorErrorDO>lambdaQuery()
                        .select(MonitorErrorDO::getEventId).eq(MonitorErrorDO::getAppCode, command.getAppCode())
                        .in(MonitorErrorDO::getEventId, eventIds(events))).stream()
                .map(MonitorErrorDO::getEventId).collect(Collectors.toSet()));
    }

    /**
     * 提取批次事件标识用于一次性去重查询。
     */
    private List<String> eventIds(List<MonitorEventCommand> events) {
        return events.stream().map(MonitorEventCommand::getEventId).collect(Collectors.toList());
    }

    /**
     * 将客户端毫秒时间戳安全转换为服务端时区时间。
     */
    private LocalDateTime clientTime(MonitorEventCommand event) {
        if (event.getClientTime() == null) {
            return null;
        }
        try {
            return LocalDateTime.ofInstant(Instant.ofEpochMilli(event.getClientTime()), ZoneId.systemDefault());
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * 标记缺失或与服务端时间偏差超过一天的客户端时间。
     */
    private boolean isClientTimeUntrusted(MonitorBatchCommand command, MonitorEventCommand event) {
        LocalDateTime clientTime = clientTime(event);
        return clientTime == null || Math.abs(ChronoUnit.HOURS.between(clientTime,
                command.getContext().getReportTime())) > 24;
    }

    /**
     * 根据 User-Agent 识别常见机器人访问。
     */
    private boolean isBot(String userAgent) {
        return userAgent != null && userAgent.toLowerCase().matches(".*(bot|crawler|spider|headless).*?");
    }

    /**
     * 对稳定错误特征计算指纹，用于同类错误聚合。
     */
    private String fingerprint(MonitorEventCommand event, String releaseVersion) {
        String source = String.join("|", safe(event.getErrorType()), normalize(event.getMessage()),
                firstStackLine(event.getStack()), safe(event.getSourceUrl()), safe(event.getLineNumber()),
                safe(releaseVersion));
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(source.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte value : digest) {
                result.append(String.format("%02x", value));
            }
            return result.toString();
        } catch (Exception e) {
            throw new IllegalStateException("无法计算监控错误指纹", e);
        }
    }

    /**
     * 归一化错误消息中的动态 UUID 和长数字。
     */
    private String normalize(String value) {
        return safe(value).replaceAll("[0-9a-fA-F-]{36}", "{uuid}").replaceAll("\\d{6,}", "{number}");
    }

    /**
     * 提取首个非空堆栈行参与错误指纹计算。
     */
    private String firstStackLine(String stack) {
        return stack == null ? "" : stack.lines().filter(line -> !line.isBlank()).findFirst().orElse("");
    }

    /**
     * 将可空指纹字段转换为空安全字符串。
     */
    private String safe(Object value) {
        return value == null ? "" : value.toString();
    }
}
