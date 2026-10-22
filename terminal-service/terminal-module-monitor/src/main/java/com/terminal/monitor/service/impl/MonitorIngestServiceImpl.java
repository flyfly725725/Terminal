package com.terminal.monitor.service.impl;

import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.enums.monitor.MonitorAppEnum;
import com.terminal.common.enums.monitor.MonitorErrorTypeEnum;
import com.terminal.common.enums.monitor.MonitorEventTypeEnum;
import com.terminal.common.enums.monitor.MonitorMetricNameEnum;
import com.terminal.common.enums.monitor.MonitorMetricRatingEnum;
import com.terminal.common.enums.monitor.MonitorNavigationTypeEnum;
import com.terminal.common.enums.monitor.MonitorPageTypeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.monitor.config.MonitorProperties;
import com.terminal.monitor.event.MonitorBatchEvent;
import com.terminal.monitor.model.command.MonitorBatchCommand;
import com.terminal.monitor.model.command.MonitorEventCommand;
import com.terminal.monitor.service.MonitorDataSanitizer;
import com.terminal.monitor.service.MonitorIngestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class MonitorIngestServiceImpl implements MonitorIngestService {

    private final MonitorProperties properties;
    private final MonitorDataSanitizer sanitizer;
    private final ApplicationEventPublisher eventPublisher;

    public MonitorIngestServiceImpl(MonitorProperties properties, MonitorDataSanitizer sanitizer,
                                    ApplicationEventPublisher eventPublisher) {
        this.properties = properties;
        this.sanitizer = sanitizer;
        this.eventPublisher = eventPublisher;
    }

    /**
     * 在监控开启时校验、清洗并异步发布一批采集事件。
     *
     * @param command 监控批次采集命令
     * @return 已进入异步处理的事件数量
     */
    @Override
    public int ingest(MonitorBatchCommand command) {
        if (!properties.isEnabled()) {
            return 0;
        }
        validateBatch(command);
        command.setSdkVersion(sanitizer.sanitizeText(command.getSdkVersion(), 32));
        command.setReleaseVersion(sanitizer.sanitizeText(command.getReleaseVersion(), 64));
        command.getEvents().forEach(this::sanitizeEvent);
        eventPublisher.publishEvent(new MonitorBatchEvent(UUID.randomUUID().toString(), command));
        return command.getEvents().size();
    }

    /**
     * 校验批次上下文、应用编码和事件数量边界。
     *
     * @param command 监控批次采集命令
     */
    private void validateBatch(MonitorBatchCommand command) {
        if (command == null || command.getContext() == null) {
            invalid("监控批次或请求上下文为空");
        }
        enumValue(MonitorAppEnum.class, command.getAppCode());
        List<MonitorEventCommand> events = command.getEvents();
        if (events == null || events.isEmpty() || events.size() > 20) {
            invalid("监控批次数量必须在 1 到 20 之间");
        }
        events.forEach(this::validateEvent);
    }

    /**
     * 校验事件公共字段并分派到具体事件类型校验。
     *
     * @param event 监控事件采集命令
     */
    private void validateEvent(MonitorEventCommand event) {
        if (event == null) {
            invalid("监控事件不能为空");
        }
        validateUuid(event.getEventId(), "eventId");
        validateUuid(event.getSessionId(), "sessionId");
        validateUuid(event.getVisitorId(), "visitorId");
        if (event.getPageViewId() != null) {
            validateUuid(event.getPageViewId(), "pageViewId");
        }
        MonitorEventTypeEnum type = enumValue(MonitorEventTypeEnum.class, event.getType());
        if (event.getPagePath() == null || !event.getPagePath().startsWith("/")
                || event.getPagePath().contains("?") || event.getPagePath().contains("#")) {
            invalid("pagePath 不合法");
        }
        switch (type) {
            case PAGE_VIEW:
                validatePageView(event);
                break;
            case WEB_VITAL:
                validateWebVital(event);
                break;
            case ERROR:
                validateError(event);
                break;
            default:
                invalid("不支持的监控事件类型");
        }
    }

    /**
     * 校验页面访问标识及内容页面的必填内容标识。
     *
     * @param event 监控事件采集命令
     */
    private void validatePageView(MonitorEventCommand event) {
        validateUuid(event.getPageViewId(), "pageViewId");
        MonitorPageTypeEnum pageType = enumValue(MonitorPageTypeEnum.class, event.getPageType());
        if ((pageType == MonitorPageTypeEnum.ARTICLE || pageType == MonitorPageTypeEnum.WIKI
                || pageType == MonitorPageTypeEnum.WIKI_ARTICLE || pageType == MonitorPageTypeEnum.MEMORY)
                && (event.getContentId() == null || event.getContentId().isBlank())) {
            invalid("当前页面类型必须提供 contentId");
        }
    }

    /**
     * 校验性能指标名称、评级、导航类型和值域。
     *
     * @param event 监控事件采集命令
     */
    private void validateWebVital(MonitorEventCommand event) {
        validateUuid(event.getPageViewId(), "pageViewId");
        enumValue(MonitorMetricNameEnum.class, event.getMetricName());
        enumValue(MonitorMetricRatingEnum.class, event.getMetricRating());
        enumValue(MonitorNavigationTypeEnum.class,
                event.getNavigationType() == null ? MonitorNavigationTypeEnum.HARD.name() : event.getNavigationType());
        BigDecimal value = event.getMetricValue();
        if (value == null || value.signum() < 0 || value.compareTo(new BigDecimal("3600000")) > 0) {
            invalid("metricValue 不合法");
        }
    }

    /**
     * 校验错误类型和必要错误信息。
     *
     * @param event 监控事件采集命令
     */
    private void validateError(MonitorEventCommand event) {
        enumValue(MonitorErrorTypeEnum.class, event.getErrorType());
        if (event.getMessage() == null || event.getMessage().isBlank()) {
            invalid("错误事件 message 不能为空");
        }
    }

    /**
     * 对事件中的路径、URL、堆栈和文本字段统一脱敏截断。
     *
     * @param event 监控事件采集命令
     */
    private void sanitizeEvent(MonitorEventCommand event) {
        event.setPagePath(sanitizer.sanitizePath(event.getPagePath(), 512));
        event.setReferrerPath(sanitizer.sanitizePath(event.getReferrerPath(), 512));
        event.setContentId(sanitizer.sanitizeText(event.getContentId(), 64));
        event.setMessage(sanitizer.sanitizeText(event.getMessage(), 1024));
        event.setStack(sanitizer.sanitizeStack(event.getStack(), 16000));
        event.setSourceUrl(sanitizer.sanitizeUrl(event.getSourceUrl(), 1024));
        event.setResourceUrl(sanitizer.sanitizeUrl(event.getResourceUrl(), 1024));
        event.setRequestPath(sanitizer.sanitizePath(event.getRequestPath(), 512));
        event.setComponentName(sanitizer.sanitizeText(event.getComponentName(), 255));
        event.setLifecycleHook(sanitizer.sanitizeText(event.getLifecycleHook(), 64));
    }

    /**
     * 校验采集链路标识符合 UUID 格式。
     *
     * @param value 待处理值
     * @param field 字段名称
     */
    private void validateUuid(String value, String field) {
        try {
            UUID.fromString(value);
        } catch (Exception e) {
            invalid(field + " 必须是 UUID");
        }
    }

    /**
     * 将外部枚举文本转换为受控枚举值。
     *
     * @param enumType 枚举类型
     * @param value 待处理值
     * @param <T> 业务数据类型
     * @return 处理结果
     */
    private <T extends Enum<T>> T enumValue(Class<T> enumType, String value) {
        try {
            return Enum.valueOf(enumType, value);
        } catch (Exception e) {
            invalid(enumType.getSimpleName() + " 不支持值: " + value);
            return null;
        }
    }

    /**
     * 统一记录监控校验失败原因并抛出参数异常。
     *
     * @param message 消息内容
     */
    private void invalid(String message) {
        log.warn("监控事件校验失败: {}", message);
        throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
    }
}
