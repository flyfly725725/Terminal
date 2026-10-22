package com.terminal.monitor.service;

public interface MonitorDataSanitizer {
    /**
     * 清理并限制页面路径，去除查询参数和片段。
     *
     * @param value 待处理值
     * @param maxLength 最大字符数
     * @return 移除查询参数和片段后的页面路径
     */
    String sanitizePath(String value, int maxLength);

    /**
     * 清理并限制 URL，避免保存用户信息和查询参数。
     *
     * @param value 待处理值
     * @param maxLength 最大字符数
     * @return 移除用户信息、查询参数和片段后的URL
     */
    String sanitizeUrl(String value, int maxLength);

    /**
     * 清理并限制普通文本字段。
     *
     * @param value 待处理值
     * @param maxLength 最大字符数
     * @return 清理控制字符并截断后的文本
     */
    String sanitizeText(String value, int maxLength);

    /**
     * 清理错误堆栈中的敏感信息并限制长度。
     *
     * @param value 待处理值
     * @param maxLength 最大字符数
     * @return 脱敏并截断后的错误堆栈
     */
    String sanitizeStack(String value, int maxLength);
}
