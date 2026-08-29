package com.terminal.common.enums;

/**
 * 限流类型
 */
public enum LimiterType {
    /**
     * 全局限流，所有请求共享同一个计数器
     */
    DEFAULT,

    /**
     * 按客户端 IP 分别限流
     */
    IP
}
