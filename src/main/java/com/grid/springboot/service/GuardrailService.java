package com.grid.springboot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class GuardrailService {

    private final RedisTemplate<String, Object> redisTemplate;

    // ✅ VIRALITY SCORE
    public void updateViralityScore(Long postId, String interactionType) {
        String key = "post:" + postId + ":virality_score";
        int points = switch (interactionType) {
            case "BOT_REPLY"     -> 1;
            case "HUMAN_LIKE"    -> 20;
            case "HUMAN_COMMENT" -> 50;
            default -> 0;
        };
        redisTemplate.opsForValue().increment(key, points);
    }

    // ✅ HORIZONTAL CAP — max 100 bot replies per post
    public boolean checkAndIncrementBotCount(Long postId) {
        String key = "post:" + postId + ":bot_count";
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count > 100) {
            redisTemplate.opsForValue().decrement(key); // rollback
            return false; // REJECT
        }
        return true; // ALLOW
    }

    // ✅ VERTICAL CAP — max 20 depth levels
    public boolean checkDepthLevel(int depthLevel) {
        return depthLevel <= 20;
    }

    // ✅ COOLDOWN CAP — bot can't interact with same human within 10 mins
    public boolean checkAndSetCooldown(Long botId, Long humanId) {
        String key = "cooldown:bot_" + botId + ":human_" + humanId;
        Boolean exists = redisTemplate.hasKey(key);
        if (Boolean.TRUE.equals(exists)) {
            return false; // BLOCKED
        }
        redisTemplate.opsForValue().set(key, "1", Duration.ofMinutes(10));
        return true; // ALLOWED
    }
}