package com.terminal.common.utils;

import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import jakarta.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * IP 地址工具类
 *
 * @author smile
 * @create 26-5-15 16:00
 */
@Slf4j
public class IpUtil {

    private static final String UNKNOWN = "unknown";
    public static final String UNKNOWN_IP = "未知";
    private static final String LOCALHOST_IP = "0:0:0:0:0:0:0:1";
    private static final String LOCALHOST_IP1 = "127.0.0.1";
    private static final String LOCALHOST_IP2 = "::1";

    /**
     * 获取客户端真实 IP 地址。
     *
     * @param request HTTP请求
     * @return 客户端真实IP地址
     */
    public static String getIpAddress(HttpServletRequest request) {
        String ip = null;

        try {
            // 1. 从 X-Forwarded-For 获取（经过 Nginx、CDN 等代理）
            ip = request.getHeader("X-Forwarded-For");
            if (StringUtils.hasText(ip) && !UNKNOWN.equalsIgnoreCase(ip)) {
                // 多次反向代理后会有多个 IP 值，第一个为真实 IP
                int index = ip.indexOf(",");
                if (index != -1) {
                    ip = ip.substring(0, index);
                }
                return getTrimmedIp(ip);
            }

            // 2. 从 X-Real-IP 获取（Nginx）
            ip = request.getHeader("X-Real-IP");
            if (StringUtils.hasText(ip) && !UNKNOWN.equalsIgnoreCase(ip)) {
                return getTrimmedIp(ip);
            }

            // 3. 从 Proxy-Client-IP 获取（Apache）
            ip = request.getHeader("Proxy-Client-IP");
            if (StringUtils.hasText(ip) && !UNKNOWN.equalsIgnoreCase(ip)) {
                return getTrimmedIp(ip);
            }

            // 4. 从 WL-Proxy-Client-IP 获取（WebLogic）
            ip = request.getHeader("WL-Proxy-Client-IP");
            if (StringUtils.hasText(ip) && !UNKNOWN.equalsIgnoreCase(ip)) {
                return getTrimmedIp(ip);
            }

            // 5. 从 HTTP_CLIENT_IP 获取
            ip = request.getHeader("HTTP_CLIENT_IP");
            if (StringUtils.hasText(ip) && !UNKNOWN.equalsIgnoreCase(ip)) {
                return getTrimmedIp(ip);
            }

            // 6. 从 HTTP_X_FORWARDED_FOR 获取
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
            if (StringUtils.hasText(ip) && !UNKNOWN.equalsIgnoreCase(ip)) {
                return getTrimmedIp(ip);
            }

            // 7. 最后从 getRemoteAddr() 获取
            ip = request.getRemoteAddr();

            // 处理本地访问的情况
            if (LOCALHOST_IP.equals(ip) || LOCALHOST_IP1.equals(ip) || LOCALHOST_IP2.equals(ip)) {
                try {
                    InetAddress inetAddress = InetAddress.getLocalHost();
                    ip = inetAddress.getHostAddress();
                } catch (UnknownHostException e) {
                    log.warn("获取本机 IP 失败", e);
                }
            }

        } catch (Exception e) {
            log.error("获取客户端 IP 地址失败", e);
        }

        ip = getTrimmedIp(ip);
        boolean validIp = isValidIp(ip);

        if (!validIp) throw new BizException(ResultCodeEnum.IP_ERROR_NOT_VALID);

        return ip;
    }

    /**
     * 获取用于登录记录和限流分组的 IP，解析失败时使用统一的未知标识。
     */
    public static String getIpAddressOrUnknown(HttpServletRequest request) {
        if (request == null) {
            return UNKNOWN_IP;
        }
        try {
            String ip = getIpAddress(request);
            return isValidIp(ip) ? ip : UNKNOWN_IP;
        } catch (RuntimeException e) {
            return UNKNOWN_IP;
        }
    }

    /**
     * 去除 IP 地址中的空格。
     *
     * @param ip IP 地址
     * @return 去除空格后的IP地址
     */
    private static String getTrimmedIp(String ip) {
        if (ip == null) {
            return "";
        }
        return ip.trim();
    }

    /**
     * 验证 IP 地址是否合法。
     *
     * @param ip IP 地址
     * @return 是否为合法IP地址
     */
    public static boolean isValidIp(String ip) {
        if (!StringUtils.hasText(ip)) {
            return false;
        }

        String regex = "^(1\\d{2}|2[0-4]\\d|25[0-5]|[1-9]\\d|\\d)\\."
                + "(1\\d{2}|2[0-4]\\d|25[0-5]|[1-9]\\d|\\d)\\."
                + "(1\\d{2}|2[0-4]\\d|25[0-5]|[1-9]\\d|\\d)\\."
                + "(1\\d{2}|2[0-4]\\d|25[0-5]|[1-9]\\d|\\d)$";

        if (ip.matches(regex)) {
            return true;
        }
        if (!ip.contains(":")) {
            return false;
        }
        try {
            // Java 会将 IPv4 映射的 IPv6 字面量解析为 IPv4 地址。
            InetAddress.getByName(ip);
            return true;
        } catch (UnknownHostException e) {
            return false;
        }
    }
}
