package com.dbakanov.chatapp.presence;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PresenceService {
    private final StringRedisTemplate stringRedisTemplate;

    private static final Duration ONLINE_TTL = Duration.ofSeconds(60);
    private static final Duration TYPING_TTL = Duration.ofSeconds(5);

    public void setUserOnline(UUID userId) {
        stringRedisTemplate.opsForValue().set(buildPresenceKey(userId), "online", ONLINE_TTL);
    }

    public void setUserOffline(UUID userId) {
        stringRedisTemplate.opsForValue().set(buildPresenceKey(userId), "offline", ONLINE_TTL);
    }

    public String getUserStatus(UUID userId) {
        return stringRedisTemplate.opsForValue().get(buildPresenceKey(userId));
    }

    public void refreshOnline(UUID userId) {
        String key = buildPresenceKey(userId);
        if (stringRedisTemplate.hasKey(key)) {
            stringRedisTemplate.expire(key, ONLINE_TTL);
        } else {
            setUserOnline(userId);
        }
    }

    private String buildPresenceKey(UUID userId) {
        return "presence:" + userId;
    }

    public void setTyping(UUID convId, UUID userId) {
        stringRedisTemplate.opsForValue().set(buildTypingKey(convId, userId), "true", TYPING_TTL);
    }

    public boolean isTyping(UUID convId, UUID userId) {
        return "true".equals(stringRedisTemplate.opsForValue().get(buildTypingKey(convId, userId)));
    }

    private String buildTypingKey(UUID convId, UUID userId) {
        return "typing:" + convId + ":" + userId;
    }
}
