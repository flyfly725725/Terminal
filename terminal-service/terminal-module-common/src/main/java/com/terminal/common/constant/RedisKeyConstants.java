package com.terminal.common.constant;

/**
 * @author smile
 * @create 26-5-15 15:00
 */
public class RedisKeyConstants {

    /**
     * 文章浏览记录前缀
     * 完整key: terminal:article:view:{articleId}
     */
    private static final String TERMINAL_IP_PRE_KEY = "terminal:article:";


    /**
     * 构建文章浏览记录的 key
     *
     * @param articleId 文章ID
     * @return Redis key
     */
    public static String buildIpKey(String articleId, String ip) {
        return TERMINAL_IP_PRE_KEY + articleId + "ip:" + ip;
    }
}
