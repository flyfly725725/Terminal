package com.terminal.web.model.vo.monitor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * 监控事件上报请求。
 */
@Data
@ApiModel(value = "监控事件上报请求")
public class MonitorEventReqVO {

    @NotBlank(message = "eventId 不能为空")
    @Size(max = 64, message = "eventId 长度不能超过64")
    private String eventId;

    @Size(max = 64, message = "pageViewId 长度不能超过64")
    private String pageViewId;

    @NotBlank(message = "sessionId 不能为空")
    @Size(max = 64, message = "sessionId 长度不能超过64")
    private String sessionId;

    @NotBlank(message = "visitorId 不能为空")
    @Size(max = 64, message = "visitorId 长度不能超过64")
    private String visitorId;

    @NotBlank(message = "事件类型不能为空")
    private String type;

    private Long clientTime;

    @NotBlank(message = "pagePath 不能为空")
    @Size(max = 512, message = "pagePath 长度不能超过512")
    private String pagePath;

    private String pageType;

    @Size(max = 64, message = "contentId 长度不能超过64")
    private String contentId;

    @Size(max = 512, message = "referrerPath 长度不能超过512")
    private String referrerPath;

    private String metricName;

    @DecimalMin(value = "0", message = "metricValue 不能小于0")
    private BigDecimal metricValue;

    private String metricRating;
    private String navigationType;
    private String errorType;

    @Size(max = 1024, message = "message 长度不能超过1024")
    private String message;

    @Size(max = 16000, message = "stack 长度不能超过16000")
    private String stack;

    @Size(max = 1024, message = "sourceUrl 长度不能超过1024")
    private String sourceUrl;

    @Size(max = 1024, message = "resourceUrl 长度不能超过1024")
    private String resourceUrl;

    @Size(max = 32, message = "resourceType 长度不能超过32")
    private String resourceType;

    @Size(max = 255, message = "componentName 长度不能超过255")
    private String componentName;

    @Size(max = 64, message = "lifecycleHook 长度不能超过64")
    private String lifecycleHook;

    private Integer lineNumber;
    private Integer columnNumber;

    @Size(max = 16, message = "requestMethod 长度不能超过16")
    private String requestMethod;

    @Size(max = 512, message = "requestPath 长度不能超过512")
    private String requestPath;

    private Integer httpStatus;
}
