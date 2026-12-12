package com.jsearch.search.security;

import com.jsearch.search.entity.ApiKey;
import com.jsearch.search.service.ApiKeyService;
import com.jsearch.search.service.RateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private static final String API_KEY_HEADER = "X-API-Key";

    private final ApiKeyService apiKeyService;
    private final RateLimitService rateLimitService;

    public ApiKeyAuthenticationFilter(
            ApiKeyService apiKeyService,
            RateLimitService rateLimitService
    ) {
        this.apiKeyService = apiKeyService;
        this.rateLimitService = rateLimitService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String rawKey = request.getHeader(API_KEY_HEADER);

        if (rawKey == null || rawKey.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        Optional<ApiKey> authenticatedKey =
                apiKeyService.authenticate(rawKey);

        System.out.println(
                "AUTH DEBUG -> authenticated="
                        + authenticatedKey.isPresent()
        );

        if (authenticatedKey.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");

            response.getWriter().write(
                    "{\"error\":\"Invalid or revoked API key\"}"
            );

            return;
        }

        ApiKey apiKey = authenticatedKey.get();

        String username =
                apiKey.getUser().getUsername();

        RateLimitService.RateLimitResult rateLimitResult =
                rateLimitService.checkRateLimit(
                        apiKey.getKeyHash(),
                        apiKey.getRateLimit()
                );

        response.setHeader(
                "X-RateLimit-Limit",
                String.valueOf(rateLimitResult.limit())
        );

        response.setHeader(
                "X-RateLimit-Remaining",
                String.valueOf(rateLimitResult.remaining())
        );

        if (!rateLimitResult.allowed()) {

            response.setStatus(429);
            response.setContentType("application/json");

            response.setHeader(
                    "Retry-After",
                    String.valueOf(
                            rateLimitResult.retryAfterSeconds()
                    )
            );

            response.getWriter().write(
                    "{\"error\":\"Rate limit exceeded. Try again later.\"}"
            );

            return;
        }

        /*
         * Build authorities from the user's role.
         *
         * Every authenticated API-key user receives ROLE_API_USER.
         * If the database role is ADMIN, they additionally receive
         * ROLE_ADMIN.
         */
        List<SimpleGrantedAuthority> authorities =
                new ArrayList<>();

        authorities.add(
                new SimpleGrantedAuthority("ROLE_API_USER")
        );

        String role = apiKey.getUser().getRole();

        if (role != null && role.equalsIgnoreCase("ADMIN")) {
            authorities.add(
                    new SimpleGrantedAuthority("ROLE_ADMIN")
            );
        }

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        authorities
                );

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        filterChain.doFilter(request, response);
    }
}