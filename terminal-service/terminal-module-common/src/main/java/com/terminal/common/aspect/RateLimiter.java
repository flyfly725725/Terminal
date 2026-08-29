package com.terminal.common.aspect;

import com.terminal.common.enums.LimiterType;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口限流注解
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimiter {

    /**
     * 限流业务标识
     *
     * @return 业务标识
     */
    String key() default "rate-limit";

    /**
     * 限流时间窗口，单位为秒
     *
     * @return 时间窗口秒数
     */
    int time() default 60;

    /**
     * 时间窗口内允许的最大请求次数
     *
     * @return 最大请求次数
     */
    int count() default 100;

    /**
     * 限流维度，默认按客户端 IP 限流
     *
     * @return 限流维度
     */
    LimiterType limitType() default LimiterType.IP;

    /**
     * Redis 异常时是否放行业务请求
     *
     * @return 是否放行业务请求
     */
    boolean failOpen() default true;
}
