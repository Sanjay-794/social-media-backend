package com.sanjay.assignment.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class NotificationService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // Check if user is in cooldown
    public boolean isInCooldown(Long userId) {
        String key = "notif:cooldown:user_" + userId;
        return redisTemplate.hasKey(key);
    }

    // Set cooldown (15 minutes)
    public void setCooldown(Long userId) {
        String key = "notif:cooldown:user_" + userId;
        redisTemplate.opsForValue().set(key, "1", 15, TimeUnit.MINUTES);
    }

    // Add to pending list
    public void addPendingNotification(Long userId, String message) {
        String key = "user:" + userId + ":pending_notifs";
        redisTemplate.opsForList().rightPush(key, message);
    }

    // Get and clear pending notifications
    public List<Object> getAndClearNotifications(Long userId) {
        String key = "user:" + userId + ":pending_notifs";

        List<Object> messages = redisTemplate.opsForList().range(key, 0, -1);

        redisTemplate.delete(key);

        return messages;
    }
}