package com.crist.platform.processingservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final StringRedisTemplate stringRedisTemplate;

    public boolean isProcessed(String eventId) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(key(eventId)));
    }

    public void markProcessed(String eventId) {
        stringRedisTemplate.opsForValue().set(key(eventId), "true", Duration.ofHours(1));
    }

    private String key(String eventId) {
        return "processed:event:" + eventId;
    }
}