package com.jsearch.search.security;

import com.jsearch.search.entity.ApiKey;
import com.jsearch.search.entity.User;
import com.jsearch.search.service.ApiKeyService;
import com.jsearch.search.service.RateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ApiKeyAuthenticationFilterTest {

    @Mock
    private ApiKeyService apiKeyService;

    @Mock
    private RateLimitService rateLimitService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    private ApiKeyAuthenticationFilter filter;

    private StringWriter responseWriter;

    @BeforeEach
    void setUp() throws Exception {

        MockitoAnnotations.openMocks(this);

        filter = new ApiKeyAuthenticationFilter(
                apiKeyService,
                rateLimitService
        );

        responseWriter = new StringWriter();

        when(response.getWriter())
                .thenReturn(new PrintWriter(responseWriter));

        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldContinueWhenApiKeyIsMissing() throws Exception {

        when(request.getHeader("X-API-Key"))
                .thenReturn(null);

        filter.doFilter(
                request,
                response,
                filterChain
        );

        verify(filterChain)
                .doFilter(request, response);

        verifyNoInteractions(apiKeyService);
        verifyNoInteractions(rateLimitService);
    }

    @Test
    void shouldContinueWhenApiKeyIsBlank() throws Exception {

        when(request.getHeader("X-API-Key"))
                .thenReturn("   ");

        filter.doFilter(
                request,
                response,
                filterChain
        );

        verify(filterChain)
                .doFilter(request, response);

        verifyNoInteractions(apiKeyService);
        verifyNoInteractions(rateLimitService);
    }

    @Test
    void shouldRejectInvalidApiKey() throws Exception {

        String rawKey = "invalid-key";

        when(request.getHeader("X-API-Key"))
                .thenReturn(rawKey);

        when(apiKeyService.authenticate(rawKey))
                .thenReturn(Optional.empty());

        filter.doFilter(
                request,
                response,
                filterChain
        );

        verify(response)
                .setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        verify(response)
                .setContentType("application/json");

        assertEquals(
                "{\"error\":\"Invalid or revoked API key\"}",
                responseWriter.toString()
        );

        verify(filterChain, never())
                .doFilter(request, response);

        verifyNoInteractions(rateLimitService);
    }

    @Test
    void shouldAuthenticateValidApiKey() throws Exception {

        String rawKey = "jsk_valid_key";

        User user = new User();
        user.setUsername("testuser");

        ApiKey apiKey = new ApiKey();
        apiKey.setKeyHash("test-hash");
        apiKey.setUser(user);
        apiKey.setRateLimit(100);

        when(request.getHeader("X-API-Key"))
                .thenReturn(rawKey);

        when(apiKeyService.authenticate(rawKey))
                .thenReturn(Optional.of(apiKey));

        when(rateLimitService.checkRateLimit(
                "test-hash",
                100
        )).thenReturn(
                new RateLimitService.RateLimitResult(
                        true,
                        100,
                        99,
                        0
                )
        );

        filter.doFilter(
                request,
                response,
                filterChain
        );

        verify(filterChain)
                .doFilter(request, response);

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        assertNotNull(authentication);

        assertEquals(
                "testuser",
                authentication.getPrincipal()
        );

        assertEquals(
                "ROLE_API_USER",
                authentication.getAuthorities()
                        .iterator()
                        .next()
                        .getAuthority()
        );
    }

    @Test
    void shouldSetRateLimitHeaders() throws Exception {

        String rawKey = "jsk_rate_limit_test";

        User user = new User();
        user.setUsername("testuser");

        ApiKey apiKey = new ApiKey();
        apiKey.setKeyHash("hash-123");
        apiKey.setUser(user);
        apiKey.setRateLimit(100);

        when(request.getHeader("X-API-Key"))
                .thenReturn(rawKey);

        when(apiKeyService.authenticate(rawKey))
                .thenReturn(Optional.of(apiKey));

        when(rateLimitService.checkRateLimit(
                "hash-123",
                100
        )).thenReturn(
                new RateLimitService.RateLimitResult(
                        true,
                        100,
                        97,
                        0
                )
        );

        filter.doFilter(
                request,
                response,
                filterChain
        );

        verify(response)
                .setHeader(
                        "X-RateLimit-Limit",
                        "100"
                );

        verify(response)
                .setHeader(
                        "X-RateLimit-Remaining",
                        "97"
                );
    }

    @Test
    void shouldRejectWhenRateLimitIsExceeded() throws Exception {

        String rawKey = "jsk_exceeded_key";

        User user = new User();
        user.setUsername("testuser");

        ApiKey apiKey = new ApiKey();
        apiKey.setKeyHash("hash-exceeded");
        apiKey.setUser(user);
        apiKey.setRateLimit(100);

        when(request.getHeader("X-API-Key"))
                .thenReturn(rawKey);

        when(apiKeyService.authenticate(rawKey))
                .thenReturn(Optional.of(apiKey));

        when(rateLimitService.checkRateLimit(
                "hash-exceeded",
                100
        )).thenReturn(
                new RateLimitService.RateLimitResult(
                        false,
                        100,
                        0,
                        45
                )
        );

        filter.doFilter(
                request,
                response,
                filterChain
        );

        verify(response)
                .setStatus(429);

        verify(response)
                .setContentType("application/json");

        verify(response)
                .setHeader(
                        "Retry-After",
                        "45"
                );

        assertEquals(
                "{\"error\":\"Rate limit exceeded. Try again later.\"}",
                responseWriter.toString()
        );

        verify(filterChain, never())
                .doFilter(request, response);
    }

    @Test
    void shouldPassCorrectKeyAndLimitToRateLimiter() throws Exception {

        String rawKey = "jsk_test_key";

        User user = new User();
        user.setUsername("rateuser");

        ApiKey apiKey = new ApiKey();
        apiKey.setKeyHash("abc123");
        apiKey.setUser(user);
        apiKey.setRateLimit(50);

        when(request.getHeader("X-API-Key"))
                .thenReturn(rawKey);

        when(apiKeyService.authenticate(rawKey))
                .thenReturn(Optional.of(apiKey));

        when(rateLimitService.checkRateLimit(
                "abc123",
                50
        )).thenReturn(
                new RateLimitService.RateLimitResult(
                        true,
                        50,
                        49,
                        0
                )
        );

        filter.doFilter(
                request,
                response,
                filterChain
        );

        verify(rateLimitService)
                .checkRateLimit(
                        "abc123",
                        50
                );

        verify(filterChain)
                .doFilter(request, response);
    }

    @Test
    void shouldNotContinueWhenRateLimitIsExceeded() throws Exception {

        String rawKey = "jsk_blocked_key";

        User user = new User();
        user.setUsername("blockeduser");

        ApiKey apiKey = new ApiKey();
        apiKey.setKeyHash("blocked-hash");
        apiKey.setUser(user);
        apiKey.setRateLimit(10);

        when(request.getHeader("X-API-Key"))
                .thenReturn(rawKey);

        when(apiKeyService.authenticate(rawKey))
                .thenReturn(Optional.of(apiKey));

        when(rateLimitService.checkRateLimit(
                "blocked-hash",
                10
        )).thenReturn(
                new RateLimitService.RateLimitResult(
                        false,
                        10,
                        0,
                        60
                )
        );

        filter.doFilter(
                request,
                response,
                filterChain
        );

        verify(filterChain, never())
                .doFilter(request, response);

        verify(response)
                .setStatus(429);

        assertEquals(
                "{\"error\":\"Rate limit exceeded. Try again later.\"}",
                responseWriter.toString()
        );
    }

    @Test
    void shouldSetAuthenticationForCorrectUser() throws Exception {

        String rawKey = "jsk_user_test";

        User user = new User();
        user.setUsername("jsearch-user");

        ApiKey apiKey = new ApiKey();
        apiKey.setKeyHash("user-hash");
        apiKey.setUser(user);
        apiKey.setRateLimit(100);

        when(request.getHeader("X-API-Key"))
                .thenReturn(rawKey);

        when(apiKeyService.authenticate(rawKey))
                .thenReturn(Optional.of(apiKey));

        when(rateLimitService.checkRateLimit(
                "user-hash",
                100
        )).thenReturn(
                new RateLimitService.RateLimitResult(
                        true,
                        100,
                        99,
                        0
                )
        );

        filter.doFilter(
                request,
                response,
                filterChain
        );

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        assertNotNull(authentication);

        assertEquals(
                "jsearch-user",
                authentication.getName()
        );
    }
}