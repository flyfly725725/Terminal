package com.terminal.common.enums.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Locale;

/**
 * 登录会话所属的客户端。
 */
@Getter
@AllArgsConstructor
public enum SessionClientTypeEnum {

    WEB("PC 前台"),
    ADMIN("管理后台"),
    MP("小程序");

    private final String displayName;

    /**
     * 将请求和已存会话中的客户端标识转换为系统支持的登录端。
     */
    public static SessionClientTypeEnum fromCode(String code) {
        if (code == null) {
            return null;
        }
        switch (code.trim().toUpperCase(Locale.ROOT)) {
            case "WEB":
                return WEB;
            case "ADMIN":
                return ADMIN;
            case "MP":
                return MP;
            default:
                return null;
        }
    }
}
