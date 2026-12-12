package com.jsearch.search.security;

import com.jsearch.search.service.ApiKeyService;
import com.jsearch.search.service.RateLimitService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final ApiKeyService apiKeyService;
    private final RateLimitService rateLimitService;

    public SecurityConfig(
            ApiKeyService apiKeyService,
            RateLimitService rateLimitService
    ) {
        this.apiKeyService = apiKeyService;
        this.rateLimitService = rateLimitService;
    }

    @Bean
    public ApiKeyAuthenticationFilter apiKeyAuthenticationFilter() {
        return new ApiKeyAuthenticationFilter(
                apiKeyService,
                rateLimitService
        );
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            ApiKeyAuthenticationFilter apiKeyAuthenticationFilter
    ) throws Exception {

        AuthenticationEntryPoint authenticationEntryPoint =
                (request, response, authException) -> {

                    response.setStatus(
                            HttpServletResponse.SC_UNAUTHORIZED
                    );

                    response.setContentType("application/json");

                    response.getWriter().write(
                            "{\"error\":\"Authentication required. Provide a valid X-API-Key header.\"}"
                    );
                };

        AccessDeniedHandler accessDeniedHandler =
                (request, response, accessDeniedException) -> {

                    response.setStatus(
                            HttpServletResponse.SC_FORBIDDEN
                    );

                    response.setContentType("application/json");

                    response.getWriter().write(
                            "{\"error\":\"Access denied. ADMIN role required.\"}"
                    );
                };

        http
                .csrf(csrf ->
                        csrf.disable()
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .exceptionHandling(exception ->
                        exception
                                .authenticationEntryPoint(
                                        authenticationEntryPoint
                                )
                                .accessDeniedHandler(
                                        accessDeniedHandler
                                )
                )

                .formLogin(form ->
                        form.disable()
                )

                .httpBasic(basic ->
                        basic.disable()
                )

                .logout(logout ->
                        logout.disable()
                )

                .authorizeHttpRequests(auth ->
                        auth
                                /*
                                 * Public health endpoints.
                                 */
                                .requestMatchers(
                                        "/actuator/health",
                                        "/v1/health",
                                        "/v1/redis/health"
                                )
                                .permitAll()

                                /*
                                 * SEARCH REQUIRES A VALID API KEY.
                                 *
                                 * The ApiKeyAuthenticationFilter authenticates
                                 * the request when X-API-Key is present.
                                 *
                                 * If no valid authentication exists,
                                 * Spring Security returns 401.
                                 */
                                .requestMatchers(
                                        "/v1/search/**"
                                )
                                .authenticated()

                                /*
                                 * Admin analytics requires ADMIN role.
                                 */
                                .requestMatchers(
                                        "/v1/admin/analytics/**"
                                )
                                .hasRole("ADMIN")

                                /*
                                 * Everything else requires authentication.
                                 */
                                .anyRequest()
                                .authenticated()
                )

                /*
                 * Run the API-key authentication before Spring's
                 * username/password authentication filter.
                 */
                .addFilterBefore(
                        apiKeyAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}