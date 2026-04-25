package com.grid.springboot.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final RedisTemplate<String, Object> redisTemplate;

    public void handleBotNotification(Long userId, String message) {
        String cooldownKey = "notif_cooldown:" + userId;
        String pendingKey  = "user:" + userId + ":pending_notifs";

        Boolean onCooldown = redisTemplate.hasKey(cooldownKey);

        if (Boolean.TRUE.equals(onCooldown)) {
            // User already got a notification recently — queue it
            redisTemplate.opsForList().rightPush(pendingKey, message);
            log.info("Notification queued for user {}: {}", userId, message);
        } else {
            // Send immediately and set 15-min cooldown
            log.info("Push Notification Sent to User {}: {}", userId, message);
            redisTemplate.opsForValue().set(cooldownKey, "1", Duration.ofMinutes(15));
        }
    }
}