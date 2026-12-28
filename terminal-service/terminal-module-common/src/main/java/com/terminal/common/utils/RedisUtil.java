package com.terminal.common.utils;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.concurrent.TimeUnit;

/**
 * Redis工具类
 */
@Component
public class RedisUtil {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 设置缓存。
     *
     * @param key 键
     * @param value 待处理值
     */
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 设置缓存并指定过期时间（毫秒）。
     *
     * @param key 键
     * @param value 待处理值
     * @param timeout 超时时间
     */
    public void set(String key, Object value, long timeout) {
        redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.MILLISECONDS);
    }

    /**
     * 设置缓存并指定过期时间和时间单位。
     *
     * @param key 键
     * @param value 待处理值
     * @param timeout 超时时间
     * @param timeUnit 时间单位
     */
    public void set(String key, Object value, long timeout, TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
    }

    /**
     * 获取缓存。
     *
     * @param key 键
     * @return 缓存键对应的值
     */
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /**
     * 删除缓存。
     *
     * @param key 键
     * @return 是否成功删除缓存
     */
    public Boolean delete(String key) {
        return redisTemplate.delete(key);
    }

    /**
     * 批量删除缓存。
     *
     * @param keys 缓存键集合
     * @return 删除的缓存键数量
     */
    public Long delete(Collection<String> keys) {
        return redisTemplate.delete(keys);
    }

    /**
     * 设置过期时间。
     *
     * @param key 键
     * @param timeout 超时时间
     * @param timeUnit 时间单位
     * @return 是否成功设置过期时间
     */
    public Boolean expire(String key, long timeout, TimeUnit timeUnit) {
        return redisTemplate.expire(key, timeout, timeUnit);
    }

    /**
     * 获取过期时间。
     *
     * @param key 键
     * @return 剩余过期秒数，未设置过期时间返回负数
     */
    public Long getExpire(String key) {
        return redisTemplate.getExpire(key);
    }

    /**
     * 判断key是否存在。
     *
     * @param key 键
     * @return 缓存键是否存在
     */
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    /**
     * 递增。
     *
     * @param key 键
     * @return 递增后的值
     */
    public Long increment(String key) {
        return redisTemplate.opsForValue().increment(key);
    }

    /**
     * 递增指定步长。
     *
     * @param key 键
     * @param delta 递增量
     * @return 递增后的值
     */
    public Long increment(String key, long delta) {
        return redisTemplate.opsForValue().increment(key, delta);
    }

    /**
     * 递减。
     *
     * @param key 键
     * @return 递减后的值
     */
    public Long decrement(String key) {
        return redisTemplate.opsForValue().decrement(key);
    }

    /**
     * Hash获取。
     *
     * @param key 键
     * @param field 字段名称
     * @return 哈希字段对应的值
     */
    public Object hashGet(String key, String field) {
        return redisTemplate.opsForHash().get(key, field);
    }

    /**
     * Hash设置。
     *
     * @param key 键
     * @param field 字段名称
     * @param value 待处理值
     */
    public void hashSet(String key, String field, Object value) {
        redisTemplate.opsForHash().put(key, field, value);
    }

    /**
     * Hash删除。
     *
     * @param key 键
     * @param fields 哈希字段
     * @return 删除的哈希字段数量
     */
    public Long hashDelete(String key, Object... fields) {
        return redisTemplate.opsForHash().delete(key, fields);
    }

    /**
     * 判断Hash中是否有该字段。
     *
     * @param key 键
     * @param field 字段名称
     * @return 哈希字段是否存在
     */
    public Boolean hashHasKey(String key, String field) {
        return redisTemplate.opsForHash().hasKey(key, field);
    }

    /**
     * 获取Hash中所有字段。
     *
     * @param key 键
     * @return 哈希的全部字段及对应值
     */
    public Object hashGetAll(String key) {
        return redisTemplate.opsForHash().entries(key);
    }
}
