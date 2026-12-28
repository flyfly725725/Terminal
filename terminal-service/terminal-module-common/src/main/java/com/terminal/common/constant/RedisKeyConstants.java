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
     * 邮箱换绑验证码前缀
     */
    private static final String TERMINAL_EMAIL_CHANGE_CODE_PRE_KEY = "terminal:email:change:";

    /**
     * 邮箱重置密码验证码前缀
     */
    private static final String TERMINAL_EMAIL_RESET_PASSWORD_CODE_PRE_KEY = "terminal:email:reset:";

    /**
     * 接口限流前缀
     */
    private static final String TERMINAL_RATE_LIMIT_PRE_KEY = "terminal:rate-limit:";

    /**
     * 全站 IP 封禁标记前缀。
     */
    public static final String TERMINAL_IP_BAN_PRE_KEY = "terminal:security:ip-ban:";

    /**
     * 构建全站 IP 封禁标记的缓存键。
     *
     * @param ip IP 地址
     * @return IP 封禁缓存键
     */
    public static String buildIpBanKey(String ip) {
        return TERMINAL_IP_BAN_PRE_KEY + ip;
    }

    /**
     * 构建文章浏览记录的 key（基于 IP）。
     *
     * @param articleId 文章ID
     * @param ip IP地址
     * @return 按IP区分的文章阅读去重缓存键
     */
    public static String buildIpKey(String articleId, String ip) {
        return TERMINAL_IP_PRE_KEY + articleId + "ip:" + ip;
    }

    /**
     * 构建文章浏览记录的 key（基于用户 ID）。
     *
     * @param articleId 文章ID
     * @param userId 用户ID
     * @return 按用户区分的文章阅读去重缓存键
     */
    public static String buildUserIdKey(String articleId, Long userId) {
        return TERMINAL_IP_PRE_KEY + articleId + "user:" + userId;
    }

    /**
     * 构建邮件验证码的 key。
     *
     * @param email 邮箱
     * @return 邮箱验证码缓存键
     */
    public static String buildEmailCodeKey(String email) {
        return TERMINAL_EMAIL_CODE_PRE_KEY + email + "code";
    }

    /**
     * 构建邮箱换绑验证码的 key。
     *
     * @param userUuid 用户 UUID
     * @param email 新邮箱
     * @return 邮箱换绑验证码缓存键
     */
    public static String buildEmailChangeCodeKey(String userUuid, String email) {
        return TERMINAL_EMAIL_CHANGE_CODE_PRE_KEY + userUuid + ":" + email;
    }

    /**
     * 构建邮箱换绑验证码发送锁的 key。
     *
     * @param userUuid 用户 UUID
     * @param email 新邮箱
     * @return 邮箱换绑验证码发送锁缓存键
     */
    public static String buildEmailChangeSendLockKey(String userUuid, String email) {
        return buildEmailChangeCodeKey(userUuid, email) + ":send-lock";
    }

    /**
     * 构建邮箱重置密码验证码的 key。
     *
     * @param email 邮箱
     * @return 邮箱重置密码验证码缓存键
     */
    public static String buildEmailResetPasswordCodeKey(String email) {
        return TERMINAL_EMAIL_RESET_PASSWORD_CODE_PRE_KEY + email;
    }

    /**
     * 构建接口限流 key。
     *
     * @param businessKey 业务标识
     * @param target 站点心跳检测目标
     * @param methodKey 接口方法标识
     * @return 接口限流缓存键
     */
    public static String buildRateLimitKey(String businessKey, String target, String methodKey) {
        return TERMINAL_RATE_LIMIT_PRE_KEY + businessKey + ":" + target + ":" + methodKey;
    }
}
