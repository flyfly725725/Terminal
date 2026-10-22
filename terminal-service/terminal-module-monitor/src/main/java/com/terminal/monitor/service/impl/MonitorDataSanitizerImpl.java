package com.terminal.monitor.service.impl;

import com.terminal.monitor.service.MonitorDataSanitizer;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.regex.Pattern;

@Service
public class MonitorDataSanitizerImpl implements MonitorDataSanitizer {

    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern PHONE = Pattern.compile("(?<!\\d)1[3-9]\\d{9}(?!\\d)");
    private static final Pattern TOKEN = Pattern.compile("(?i)(bearer|token|authorization)[=: ]+[^\\s,;]+");
    private static final Pattern LONG_NUMBER = Pattern.compile("(?<!\\d)\\d{8,}(?!\\d)");

    /**
     * 规范化页面路径并删除查询参数和片段。
     *
     * @param value 待处理值
     * @param maxLength 最大字符数
     * @return 移除查询参数和片段后的页面路径
     */
    @Override
    public String sanitizePath(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        String path = value.trim();
        int queryIndex = path.indexOf('?');
        if (queryIndex >= 0) {
            path = path.substring(0, queryIndex);
        }
        int fragmentIndex = path.indexOf('#');
        if (fragmentIndex >= 0) {
            path = path.substring(0, fragmentIndex);
        }
        return truncate(path, maxLength);
    }

    /**
     * 规范化 URL 并删除用户信息、查询参数和片段。
     *
     * @param value 待处理值
     * @param maxLength 最大字符数
     * @return 移除用户信息、查询参数和片段后的URL
     */
    @Override
    public String sanitizeUrl(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        try {
            URI uri = URI.create(value.trim());
            String path = uri.getPath();
            return truncate(path == null || path.isBlank() ? "/" : path, maxLength);
        } catch (IllegalArgumentException ignored) {
            return sanitizePath(value, maxLength);
        }
    }

    /**
     * 删除控制字符并按字段容量截断普通文本。
     *
     * @param value 待处理值
     * @param maxLength 最大字符数
     * @return 清理控制字符并截断后的文本
     */
    @Override
    public String sanitizeText(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        String result = EMAIL.matcher(value).replaceAll("[email]");
        result = PHONE.matcher(result).replaceAll("[phone]");
        result = TOKEN.matcher(result).replaceAll("$1=[redacted]");
        result = LONG_NUMBER.matcher(result).replaceAll("[number]");
        return truncate(result, maxLength);
    }

    /**
     * 对错误堆栈中的敏感键值进行脱敏并限制长度。
     *
     * @param value 待处理值
     * @param maxLength 最大字符数
     * @return 脱敏并截断后的错误堆栈
     */
    @Override
    public String sanitizeStack(String value, int maxLength) {
        return sanitizeText(value, maxLength);
    }

    /**
     * 按最大字符数安全截断可空文本。
     *
     * @param value 待处理值
     * @param maxLength 最大字符数
     * @return 按长度限制截断后的文本
     */
    private String truncate(String value, int maxLength) {
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
