package com.jsearch.search.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class RateLimitService {

    private static final String KEY_PREFIX = "jsearch:ratelimit:";
    private static final long WINDOW_MILLIS = 60_000L;

    private static final String RATE_LIMIT_SCRIPT = """
            local current = redis.call('INCR', KEYS[1])

            if current == 1 then
                redis.call('EXPIRE', KEYS[1], ARGV[1])
            end

            local ttl = redis.call('TTL', KEYS[1])

            return {current, ttl}
            """;

    private final StringRedisTemplate redisTemplate;

    @SuppressWarnings("rawtypes")
    private final DefaultRedisScript<List> rateLimitScript;

    private final Map<String, LocalWindow> localFallbackWindows =
            new ConcurrentHashMap<>();

    public RateLimitService(
            StringRedisTemplate redisTemplate
    ) {
        this.redisTemplate = redisTemplate;

        this.rateLimitScript =
                new DefaultRedisScript<>(
                        RATE_LIMIT_SCRIPT,
                        List.class
                );
    }

    @SuppressWarnings("unchecked")
    public RateLimitResult checkRateLimit(
            String keyHash,
            int rateLimit
    ) {

        if (keyHash == null || keyHash.isBlank()) {
            return new RateLimitResult(
                    true,
                    rateLimit,
                    rateLimit,
                    0
            );
        }

        if (rateLimit <= 0) {
            rateLimit = 1;
        }

        String redisKey =
                KEY_PREFIX + keyHash;

        List<Long> result;
        try {
            result =
                    redisTemplate.execute(
                            rateLimitScript,
                            List.of(redisKey),
                            "60"
                    );
        } catch (RuntimeException ex) {
            /*
             * Fall back to an in-memory fixed window if Redis is unreachable
             * so search and indexing remain operational without Redis.
             */
            return checkLocalFallback(keyHash, rateLimit);
        }

        if (result == null || result.size() < 2) {
            return new RateLimitResult(
                    false,
                    rateLimit,
                    0,
                    60
            );
        }

        long requestCount =
                result.get(0);

        long ttl =
                result.get(1);

        if (requestCount > rateLimit) {

            long retryAfter =
                    Math.max(ttl, 1);

            return new RateLimitResult(
                    false,
                    rateLimit,
                    0,
                    retryAfter
            );
        }

        int remaining =
                Math.max(
                        rateLimit -
                                (int) requestCount,
                        0
                );

        return new RateLimitResult(
                true,
                rateLimit,
                remaining,
                0
        );
    }

    private RateLimitResult checkLocalFallback(
            String keyHash,
            int rateLimit
    ) {
        long now = System.currentTimeMillis();

        LocalWindow window = localFallbackWindows.compute(
                keyHash,
                (k, existing) -> {
                    if (existing == null || now - existing.windowStartMs >= WINDOW_MILLIS) {
                        return new LocalWindow(now, new AtomicLong(1));
                    }
                    existing.count.incrementAndGet();
                    return existing;
                }
        );

        long count = window.count.get();
        if (count > rateLimit) {
            long elapsedSeconds = (now - window.windowStartMs) / 1000L;
            long retryAfter = Math.max(60L - elapsedSeconds, 1L);
            return new RateLimitResult(false, rateLimit, 0, retryAfter);
        }

        int remaining = Math.max(rateLimit - (int) count, 0);
        return new RateLimitResult(true, rateLimit, remaining, 0);
    }

    private record LocalWindow(long windowStartMs, AtomicLong count) {
    }

    public record RateLimitResult(
            boolean allowed,
            int limit,
            int remaining,
            long retryAfterSeconds
    ) {
    }
}
