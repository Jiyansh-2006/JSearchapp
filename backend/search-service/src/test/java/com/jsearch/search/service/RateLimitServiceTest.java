package com.jsearch.search.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RateLimitServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    private RateLimitService rateLimitService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        rateLimitService =
                new RateLimitService(redisTemplate);
    }

    @Test
    void shouldAllowRequestWhenKeyIsNull() {

        RateLimitService.RateLimitResult result =
                rateLimitService.checkRateLimit(
                        null,
                        100
                );

        assertTrue(result.allowed());
        assertEquals(100, result.limit());
        assertEquals(100, result.remaining());
        assertEquals(0, result.retryAfterSeconds());

        verifyNoInteractions(redisTemplate);
    }

    @Test
    void shouldAllowRequestWhenKeyIsBlank() {

        RateLimitService.RateLimitResult result =
                rateLimitService.checkRateLimit(
                        "   ",
                        100
                );

        assertTrue(result.allowed());
        assertEquals(100, result.limit());
        assertEquals(100, result.remaining());
        assertEquals(0, result.retryAfterSeconds());

        verifyNoInteractions(redisTemplate);
    }

    @Test
    void shouldNormalizeNonPositiveRateLimit() {

        when(redisTemplate.execute(
                any(DefaultRedisScript.class),
                anyList(),
                anyString()
        )).thenReturn(List.of(1L, 60L));

        RateLimitService.RateLimitResult result =
                rateLimitService.checkRateLimit(
                        "test-hash",
                        0
                );

        assertEquals(1, result.limit());
        assertEquals(0, result.remaining());
        assertTrue(result.allowed());

        verify(redisTemplate).execute(
                any(DefaultRedisScript.class),
                eq(List.of("jsearch:ratelimit:test-hash")),
                eq("60")
        );
    }

    @Test
    void shouldAllowFirstRequest() {

        when(redisTemplate.execute(
                any(DefaultRedisScript.class),
                anyList(),
                anyString()
        )).thenReturn(List.of(1L, 60L));

        RateLimitService.RateLimitResult result =
                rateLimitService.checkRateLimit(
                        "abc123",
                        100
                );

        assertTrue(result.allowed());
        assertEquals(100, result.limit());
        assertEquals(99, result.remaining());
        assertEquals(0, result.retryAfterSeconds());
    }

    @Test
    void shouldAllowRequestWithinLimit() {

        when(redisTemplate.execute(
                any(DefaultRedisScript.class),
                anyList(),
                anyString()
        )).thenReturn(List.of(50L, 30L));

        RateLimitService.RateLimitResult result =
                rateLimitService.checkRateLimit(
                        "abc123",
                        100
                );

        assertTrue(result.allowed());
        assertEquals(100, result.limit());
        assertEquals(50, result.remaining());
        assertEquals(0, result.retryAfterSeconds());
    }

    @Test
    void shouldRejectRequestWhenLimitIsExceeded() {

        when(redisTemplate.execute(
                any(DefaultRedisScript.class),
                anyList(),
                anyString()
        )).thenReturn(List.of(101L, 45L));

        RateLimitService.RateLimitResult result =
                rateLimitService.checkRateLimit(
                        "abc123",
                        100
                );

        assertFalse(result.allowed());
        assertEquals(100, result.limit());
        assertEquals(0, result.remaining());
        assertEquals(45, result.retryAfterSeconds());
    }

    @Test
    void shouldUseMinimumRetryAfterOfOneSecond() {

        when(redisTemplate.execute(
                any(DefaultRedisScript.class),
                anyList(),
                anyString()
        )).thenReturn(List.of(101L, 0L));

        RateLimitService.RateLimitResult result =
                rateLimitService.checkRateLimit(
                        "abc123",
                        100
                );

        assertFalse(result.allowed());
        assertEquals(0, result.remaining());
        assertEquals(1, result.retryAfterSeconds());
    }

    @Test
    void shouldRejectWhenRedisReturnsInvalidResult() {

        when(redisTemplate.execute(
                any(DefaultRedisScript.class),
                anyList(),
                anyString()
        )).thenReturn(null);

        RateLimitService.RateLimitResult result =
                rateLimitService.checkRateLimit(
                        "abc123",
                        100
                );

        assertFalse(result.allowed());
        assertEquals(100, result.limit());
        assertEquals(0, result.remaining());
        assertEquals(60, result.retryAfterSeconds());
    }

    @Test
    void shouldRejectWhenRedisReturnsIncompleteResult() {

        when(redisTemplate.execute(
                any(DefaultRedisScript.class),
                anyList(),
                anyString()
        )).thenReturn(List.of(1L));

        RateLimitService.RateLimitResult result =
                rateLimitService.checkRateLimit(
                        "abc123",
                        100
                );

        assertFalse(result.allowed());
        assertEquals(100, result.limit());
        assertEquals(0, result.remaining());
        assertEquals(60, result.retryAfterSeconds());
    }
}