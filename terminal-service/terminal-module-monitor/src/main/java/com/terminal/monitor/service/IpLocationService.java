package com.terminal.monitor.service;

public interface IpLocationService {
    /**
     * 根据客户端 IP 解析可用于日志展示的归属地。
     *
     * @param ipAddress IP地址
     * @return IP归属地展示文本
     */
    String resolve(String ipAddress);
}
