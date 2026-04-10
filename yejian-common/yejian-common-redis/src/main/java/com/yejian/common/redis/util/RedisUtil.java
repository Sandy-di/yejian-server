package com.yejian.common.redis.util;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.concurrent.TimeUnit;

/**
 * Redis 工具类 — 封装常用操作
 */
@Component
@RequiredArgsConstructor
public class RedisUtil {

    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;

    // ========== 通用操作 ==========

    public boolean expire(String key, long timeout, TimeUnit unit) {
        return Boolean.TRUE.equals(redisTemplate.expire(key, timeout, unit));
    }

    public long getExpire(String key) {
        Long ttl = redisTemplate.getExpire(key);
        return ttl != null ? ttl : -2L;
    }

    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public boolean delete(String key) {
        return Boolean.TRUE.equals(redisTemplate.delete(key));
    }

    public long delete(Collection<String> keys) {
        Long count = redisTemplate.delete(keys);
        return count != null ? count : 0L;
    }

    // ========== String 操作 ==========

    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    public void set(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public <T> T get(String key, Class<T> clazz) {
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        return clazz.cast(value);
    }

    /**
     * 设置不存在时才写入（分布式锁场景）
     */
    public boolean setIfAbsent(String key, Object value, long timeout, TimeUnit unit) {
        Boolean result = redisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit);
        return Boolean.TRUE.equals(result);
    }

    // ========== Hash 操作 ==========

    public void hSet(String key, String hashKey, Object value) {
        redisTemplate.opsForHash().put(key, hashKey, value);
    }

    public Object hGet(String key, String hashKey) {
        return redisTemplate.opsForHash().get(key, hashKey);
    }

    public void hDelete(String key, Object... hashKeys) {
        redisTemplate.opsForHash().delete(key, hashKeys);
    }

    // ========== 计数器（投票实时统计） ==========

    public long increment(String key) {
        Long result = redisTemplate.opsForValue().increment(key);
        return result != null ? result : 0L;
    }

    public long increment(String key, long delta) {
        Long result = redisTemplate.opsForValue().increment(key, delta);
        return result != null ? result : 0L;
    }

    // ========== 验证码专用 ==========

    /**
     * 存储验证码，5分钟过期
     */
    public void setVerifyCode(String phone, String code) {
        String key = "verify:code:" + phone;
        stringRedisTemplate.opsForValue().set(key, code, 5, TimeUnit.MINUTES);
    }

    /**
     * 校验验证码
     */
    public boolean checkVerifyCode(String phone, String code) {
        String key = "verify:code:" + phone;
        String stored = stringRedisTemplate.opsForValue().get(key);
        if (stored != null && stored.equals(code)) {
            stringRedisTemplate.delete(key);
            return true;
        }
        return false;
    }

    // ========== Sa-Token 会话存储 ==========

    /**
     * 缓存用户 token
     */
    public void setUserToken(Long userId, String token, long timeout, TimeUnit unit) {
        String key = "user:token:" + userId;
        stringRedisTemplate.opsForValue().set(key, token, timeout, unit);
    }

    public String getUserToken(Long userId) {
        String key = "user:token:" + userId;
        return stringRedisTemplate.opsForValue().get(key);
    }

    public void deleteUserToken(Long userId) {
        String key = "user:token:" + userId;
        stringRedisTemplate.delete(key);
    }
}
