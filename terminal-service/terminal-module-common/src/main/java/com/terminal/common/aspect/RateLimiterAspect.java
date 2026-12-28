package com.terminal.common.aspect;

import com.terminal.common.constant.RedisKeyConstants;
import com.terminal.common.enums.LimiterType;
import com.terminal.common.enums.ResultCodeEnum;
import com.terminal.common.exception.BizException;
import com.terminal.common.utils.IpUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Collections;

/**
 * Redis Lua 接口限流切面
 */
@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
@Slf4j
public class RateLimiterAspect {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource(name = "rateLimiterScript")
    private DefaultRedisScript<Long> rateLimiterScript;

    @Resource
    private HttpServletRequest request;

    /**
     * 接口执行前进行限流校验。
     *
     * @param joinPoint 切面连接点
     * @param rateLimiter 接口限流注解
     */
    @Before("@annotation(rateLimiter)")
    public void doBefore(JoinPoint joinPoint, RateLimiter rateLimiter) {
        validateConfig(rateLimiter);
        String redisKey = buildRedisKey(joinPoint, rateLimiter);

        try {
            Long current = redisTemplate.execute(rateLimiterScript, Collections.singletonList(redisKey),
                    rateLimiter.count(), rateLimiter.time());
            if (current == null) {
                throw new IllegalStateException("Redis Lua 限流脚本未返回结果");
            }
            if (current > rateLimiter.count()) {
                log.warn("接口触发限流, key: {}, limit: {}, window: {}s", redisKey, rateLimiter.count(),
                        rateLimiter.time());
                throw new BizException(ResultCodeEnum.RATE_LIMITED);
            }
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("执行接口限流失败, key: {}, failOpen: {}", redisKey, rateLimiter.failOpen(), e);
            if (!rateLimiter.failOpen()) {
                throw new BizException(ResultCodeEnum.RATE_LIMITER_ERROR);
            }
        }
    }

    /**
     * 根据业务标识、限流维度和接口方法构建 Redis key。
     *
     * @param joinPoint 当前接口连接点
     * @param rateLimiter 接口限流注解
     * @return Redis 限流 key
     */
    private String buildRedisKey(JoinPoint joinPoint, RateLimiter rateLimiter) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String methodKey = method.getDeclaringClass().getName() + ":" + method.getName();
        String target = "global";
        if (rateLimiter.limitType() == LimiterType.IP) {
            target = "ip:" + IpUtil.getIpAddress(request);
        }
        return RedisKeyConstants.buildRateLimitKey(rateLimiter.key(), target, methodKey);
    }

    /**
     * 校验限流时间窗口和请求次数。
     *
     * @param rateLimiter 接口限流注解
     */
    private void validateConfig(RateLimiter rateLimiter) {
        if (rateLimiter.time() <= 0 || rateLimiter.count() <= 0) {
            throw new IllegalArgumentException("限流时间窗口和请求次数必须大于0");
        }
    }
}
