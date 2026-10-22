package com.terminal.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.script.DefaultRedisScript;

/**
 * Redis Lua 限流配置
 */
@Configuration
public class RateLimiterConfig {

    private static final String RATE_LIMITER_SCRIPT = "local current = tonumber(redis.call('get', KEYS[1]) or '0')\n"
            + "local limit = tonumber(ARGV[1])\n"
            + "local window = tonumber(ARGV[2])\n"
            + "if current >= limit then\n"
            + "    return limit + 1\n"
            + "end\n"
            + "current = redis.call('incr', KEYS[1])\n"
            + "if current == 1 then\n"
            + "    redis.call('expire', KEYS[1], window)\n"
            + "end\n"
            + "return current";

    /**
     * 注册固定窗口限流 Lua 脚本。
     *
     * @return Redis Lua 脚本
     */
    @Bean
    public DefaultRedisScript<Long> rateLimiterScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptText(RATE_LIMITER_SCRIPT);
        script.setResultType(Long.class);
        return script;
    }
}
