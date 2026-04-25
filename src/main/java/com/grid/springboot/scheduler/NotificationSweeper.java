package com.grid.springboot.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationSweeper {

    private final RedisTemplate<String, Object> redisTemplate;

    @Scheduled(fixedRate = 300000) // every 5 minutes
    public void sweepPendingNotifications() {
        log.info("CRON Sweeper running...");

        Set<String> keys = redisTemplate.keys("user:*:pending_notifs");
        if (keys == null || keys.isEmpty()) {
            log.info("No pending notifications found.");
            return;
        }

        for (String key : keys) {
            List<Object> messages = redisTemplate.opsForList().range(key, 0, -1);
            if (messages == null || messages.isEmpty()) continue;

            // Delete the list first
            redisTemplate.delete(key);

            String first = messages.get(0).toString();
            int others = messages.size() - 1;

            if (others > 0) {
                log.info("Summarized Push Notification: {} and [{}] others interacted with your posts.",
                        first, others);
            } else {
                log.info("Summarized Push Notification: {}", first);
            }
        }
    }
}