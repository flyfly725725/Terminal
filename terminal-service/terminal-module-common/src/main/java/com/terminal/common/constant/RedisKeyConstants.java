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
     * 邮件验证码前缀
     * 完整key: terminal:email:code:{email}
     */
    private static final String TERMINAL_EMAIL_CODE_PRE_KEY = "terminal:email:";

    /**
     * 构建文章浏览记录的 key（基于 IP）
     *
     * @param articleId 文章ID
     * @param ip        IP地址
     * @return Redis key
     */
    public static String buildIpKey(String articleId, String ip) {
        return TERMINAL_IP_PRE_KEY + articleId + "ip:" + ip;
    }

    /**
     * 构建文章浏览记录的 key（基于用户 ID）
     *
     * @param articleId 文章ID
     * @param userId    用户ID
     * @return Redis key
     */
    public static String buildUserIdKey(String articleId, Long userId) {
        return TERMINAL_IP_PRE_KEY + articleId + "user:" + userId;
    }

    /**
     * 构建邮件验证码的 key
     *
     * @param email
     * @return
     */
    public static String buildEmailCodeKey(String email) {
        return TERMINAL_EMAIL_CODE_PRE_KEY + email + "code";
    }
}
