package com.terminal.common.utils;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 从登录请求标识浏览器及操作系统。
 */
public final class UserAgentParseUtil {

    private static final Pattern EDGE = Pattern.compile("(?:Edg(?:A|iOS)?|Edge)/(\\d+)");
    private static final Pattern CHROME = Pattern.compile("(?:Chrome|CriOS)/(\\d+)");
    private static final Pattern FIREFOX = Pattern.compile("(?:Firefox|FxiOS)/(\\d+)");
    private static final Pattern SAFARI_VERSION = Pattern.compile("Version/(\\d+)");
    private static final String MINI_PROGRAM = "微信小程序";

    private UserAgentParseUtil() {
    }

    /**
     * 识别调用公共登录接口的微信小程序请求。
     */
    public static boolean isMiniProgram(String userAgent, String referer) {
        return (userAgent != null && userAgent.toLowerCase(Locale.ROOT).contains("miniprogram"))
                || (referer != null && referer.startsWith("https://servicewechat.com/"));
    }

    /**
     * 生成会话列表使用的浏览器名称及主版本。
     */
    public static String parseBrowser(String userAgent, boolean miniProgram) {
        if (miniProgram || isMiniProgram(userAgent, null)) {
            return MINI_PROGRAM;
        }
        if (userAgent == null) {
            return "未知浏览器";
        }
        if (userAgent.toLowerCase(Locale.ROOT).contains("micromessenger")) {
            return "微信客户端";
        }
        String browser = matchVersion(userAgent, EDGE, "Edge");
        if (browser == null) {
            browser = matchVersion(userAgent, FIREFOX, "Firefox");
        }
        if (browser == null) {
            browser = matchVersion(userAgent, CHROME, "Chrome");
        }
        if (browser == null && userAgent.contains("Safari/")) {
            browser = matchVersion(userAgent, SAFARI_VERSION, "Safari");
        }
        return browser == null ? "未知浏览器" : browser;
    }

    /**
     * 将登录设备的系统归并为会话列表中展示的系统名称。
     */
    public static String parseOs(String userAgent, boolean miniProgram) {
        if (miniProgram || isMiniProgram(userAgent, null)) {
            return MINI_PROGRAM;
        }
        String agent = userAgent == null ? "" : userAgent.toLowerCase(Locale.ROOT);
        if (agent.contains("windows")) {
            return "Windows";
        }
        if (agent.contains("android")) {
            return "Android";
        }
        if (agent.contains("iphone") || agent.contains("ipad") || agent.contains("ipod")) {
            return "iOS";
        }
        if (agent.contains("macintosh") || agent.contains("mac os")) {
            return "macOS";
        }
        return agent.contains("linux") ? "Linux" : "未知系统";
    }

    /**
     * 从浏览器的 UA 标记截取用于展示的主版本。
     */
    private static String matchVersion(String userAgent, Pattern pattern, String browser) {
        Matcher matcher = pattern.matcher(userAgent);
        return matcher.find() ? browser + " " + matcher.group(1) : null;
    }
}
