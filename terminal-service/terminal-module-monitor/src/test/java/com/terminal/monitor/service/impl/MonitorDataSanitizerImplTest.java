package com.terminal.monitor.service.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class MonitorDataSanitizerImplTest {

    private final MonitorDataSanitizerImpl sanitizer = new MonitorDataSanitizerImpl();

    /**
     * 验证路径、URL、文本和堆栈中的敏感数据会被正确清理。
     */
    @Test
    void shouldRemoveQueryAndSensitiveText() {
        assertEquals("/article/1", sanitizer.sanitizePath("/article/1?token=secret#title", 512));
        assertEquals("/assets/app.js", sanitizer.sanitizeUrl("https://example.com/assets/app.js?v=1", 1024));

        String sanitized = sanitizer.sanitizeText("mail user@example.com authorization=secret 13800138000", 1024);
        assertFalse(sanitized.contains("user@example.com"));
        assertFalse(sanitized.contains("secret"));
        assertFalse(sanitized.contains("13800138000"));
    }
}
