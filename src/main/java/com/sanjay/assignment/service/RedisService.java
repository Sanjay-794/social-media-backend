package com.sanjay.assignment.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class RedisService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public void incrementScore(String key, int value) {
        redisTemplate.opsForValue().increment(key, value);
    }

    // 1. Increment bot count (atomic)
    public Long incrementBotCount(String key) {
        return redisTemplate.opsForValue().increment(key, 1);
    }

    // 2. Check if key exists (for cooldown)
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    // 3. Set cooldown with TTL
    public void setCooldown(String key, long minutes) {
        redisTemplate.opsForValue().set(key, "1", minutes, TimeUnit.MINUTES);
    }

    public Object getScore(String key) {
        return redisTemplate.opsForValue().get(key);
    }
}