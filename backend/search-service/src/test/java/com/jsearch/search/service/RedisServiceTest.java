package com.jsearch.search.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RedisServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private RedisConnectionFactory connectionFactory;

    @Mock
    private RedisConnection redisConnection;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private RedisService redisService;

    @BeforeEach
    void setUp() {

        MockitoAnnotations.openMocks(this);

        redisService =
                new RedisService(redisTemplate);
    }

    @Test
    void shouldReturnTrueWhenRedisReturnsPong() {

        when(redisTemplate.getConnectionFactory())
                .thenReturn(connectionFactory);

        when(connectionFactory.getConnection())
                .thenReturn(redisConnection);

        when(redisConnection.ping())
                .thenReturn("PONG");

        boolean result =
                redisService.isAvailable();

        assertTrue(result);

        verify(redisTemplate)
                .getConnectionFactory();

        verify(connectionFactory)
                .getConnection();

        verify(redisConnection)
                .ping();
    }

    @Test
    void shouldReturnTrueWhenRedisReturnsPongInDifferentCase() {

        when(redisTemplate.getConnectionFactory())
                .thenReturn(connectionFactory);

        when(connectionFactory.getConnection())
                .thenReturn(redisConnection);

        when(redisConnection.ping())
                .thenReturn("pong");

        boolean result =
                redisService.isAvailable();

        assertTrue(result);
    }

    @Test
    void shouldReturnFalseWhenRedisReturnsUnexpectedResponse() {

        when(redisTemplate.getConnectionFactory())
                .thenReturn(connectionFactory);

        when(connectionFactory.getConnection())
                .thenReturn(redisConnection);

        when(redisConnection.ping())
                .thenReturn("OK");

        boolean result =
                redisService.isAvailable();

        assertFalse(result);
    }

    @Test
    void shouldReturnFalseWhenRedisReturnsNull() {

        when(redisTemplate.getConnectionFactory())
                .thenReturn(connectionFactory);

        when(connectionFactory.getConnection())
                .thenReturn(redisConnection);

        when(redisConnection.ping())
                .thenReturn(null);

        boolean result =
                redisService.isAvailable();

        assertFalse(result);
    }

    @Test
    void shouldReturnFalseWhenConnectionFactoryIsNull() {

        when(redisTemplate.getConnectionFactory())
                .thenReturn(null);

        boolean result =
                redisService.isAvailable();

        assertFalse(result);
    }

    @Test
    void shouldReturnFalseWhenRedisConnectionThrowsException() {

        when(redisTemplate.getConnectionFactory())
                .thenReturn(connectionFactory);

        when(connectionFactory.getConnection())
                .thenThrow(
                        new RuntimeException(
                                "Redis unavailable"
                        )
                );

        boolean result =
                redisService.isAvailable();

        assertFalse(result);
    }

    @Test
    void shouldReturnFalseWhenPingThrowsException() {

        when(redisTemplate.getConnectionFactory())
                .thenReturn(connectionFactory);

        when(connectionFactory.getConnection())
                .thenReturn(redisConnection);

        when(redisConnection.ping())
                .thenThrow(
                        new RuntimeException(
                                "Connection failed"
                        )
                );

        boolean result =
                redisService.isAvailable();

        assertFalse(result);
    }

    @Test
    void shouldSetTestValue() {

        when(redisTemplate.opsForValue())
                .thenReturn(valueOperations);

        redisService.setTestValue(
                "test-key",
                "test-value"
        );

        verify(valueOperations)
                .set(
                        "test-key",
                        "test-value",
                        Duration.ofMinutes(5)
                );
    }

    @Test
    void shouldGetTestValue() {

        when(redisTemplate.opsForValue())
                .thenReturn(valueOperations);

        when(valueOperations.get("test-key"))
                .thenReturn("test-value");

        String result =
                redisService.getTestValue(
                        "test-key"
                );

        assertEquals(
                "test-value",
                result
        );

        verify(valueOperations)
                .get("test-key");
    }

    @Test
    void shouldReturnNullWhenTestValueDoesNotExist() {

        when(redisTemplate.opsForValue())
                .thenReturn(valueOperations);

        when(valueOperations.get("missing-key"))
                .thenReturn(null);

        String result =
                redisService.getTestValue(
                        "missing-key"
                );

        assertNull(result);

        verify(valueOperations)
                .get("missing-key");
    }

    @Test
    void shouldDeleteTestValue() {

        redisService.deleteTestValue(
                "test-key"
        );

        verify(redisTemplate)
                .delete("test-key");
    }

    @Test
    void shouldSetValueWithExactlyFiveMinuteTtl() {

        when(redisTemplate.opsForValue())
                .thenReturn(valueOperations);

        redisService.setTestValue(
                "ttl-key",
                "ttl-value"
        );

        verify(valueOperations)
                .set(
                        eq("ttl-key"),
                        eq("ttl-value"),
                        eq(Duration.ofMinutes(5))
                );
    }

    @Test
    void shouldHandleNullValueWhenSetting() {

        when(redisTemplate.opsForValue())
                .thenReturn(valueOperations);

        redisService.setTestValue(
                "test-key",
                null
        );

        verify(valueOperations)
                .set(
                        "test-key",
                        null,
                        Duration.ofMinutes(5)
                );
    }

    @Test
    void shouldHandleNullValueWhenGetting() {

        when(redisTemplate.opsForValue())
                .thenReturn(valueOperations);

        when(valueOperations.get(null))
                .thenReturn(null);

        String result =
                redisService.getTestValue(null);

        assertNull(result);

        verify(valueOperations)
                .get(null);
    }

    @Test
    void shouldDeleteNullKey() {

        redisService.deleteTestValue(null);

        verify(redisTemplate)
                .delete((String) null);
    }
}