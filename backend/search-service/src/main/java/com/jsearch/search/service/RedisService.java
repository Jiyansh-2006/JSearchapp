package com.jsearch.search.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RedisService {

    private final StringRedisTemplate redisTemplate;

    public RedisService(
            StringRedisTemplate redisTemplate
    ) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isAvailable() {

        try {

            String response =
                    redisTemplate
                            .getConnectionFactory()
                            .getConnection()
                            .ping();

            return "PONG".equalsIgnoreCase(response);

        } catch (Exception e) {

            return false;
        }
    }

    public void setTestValue(
            String key,
            String value
    ) {

        redisTemplate.opsForValue().set(
                key,
                value,
                Duration.ofMinutes(5)
        );
    }

    public String getTestValue(
            String key
    ) {

        return redisTemplate
                .opsForValue()
                .get(key);
    }

    public void deleteTestValue(
            String key
    ) {

        redisTemplate.delete(key);
    }
}