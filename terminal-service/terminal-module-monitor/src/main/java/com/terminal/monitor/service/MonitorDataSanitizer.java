package com.terminal.monitor.service;

public interface MonitorDataSanitizer {
    /**
     * 清理并限制页面路径，去除查询参数和片段。
     */
    String sanitizePath(String value, int maxLength);

    /**
     * 清理并限制 URL，避免保存用户信息和查询参数。
     */
    String sanitizeUrl(String value, int maxLength);

    /**
     * 清理并限制普通文本字段。
     */
    String sanitizeText(String value, int maxLength);

    /**
     * 清理错误堆栈中的敏感信息并限制长度。
     */
    String sanitizeStack(String value, int maxLength);
}
