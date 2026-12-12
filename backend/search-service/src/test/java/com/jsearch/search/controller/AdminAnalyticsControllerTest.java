package com.jsearch.search.controller;

import com.jsearch.search.dto.AnalyticsSummaryResponse;
import com.jsearch.search.service.AnalyticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminAnalyticsControllerTest {

    @Mock
    private AnalyticsService analyticsService;

    private AdminAnalyticsController controller;

    @BeforeEach
    void setUp() {
        controller =
                new AdminAnalyticsController(
                        analyticsService
                );
    }

    @Test
    void shouldReturnAnalyticsSummary() {

        LocalDateTime start =
                LocalDateTime.of(
                        2026, 9, 1, 0, 0
                );

        LocalDateTime end =
                LocalDateTime.of(
                        2026, 9, 11, 23, 59
                );

        AnalyticsSummaryResponse expected =
                new AnalyticsSummaryResponse(
                        100L,
                        10L,
                        25.5,
                        50L,
                        java.util.List.of(),
                        java.util.List.of()
                );

        when(
                analyticsService.getSummary(
                        start,
                        end,
                        10
                )
        ).thenReturn(expected);

        ResponseEntity<AnalyticsSummaryResponse> response =
                controller.getSummary(
                        start,
                        end,
                        10
                );

        assertEquals(200, response.getStatusCode().value());
        assertSame(expected, response.getBody());

        verify(
                analyticsService
        ).getSummary(
                start,
                end,
                10
        );
    }

    @Test
    void shouldUseLastSevenDaysWhenDatesAreMissing() {

        AnalyticsSummaryResponse expected =
                new AnalyticsSummaryResponse(
                        0L,
                        0L,
                        0.0,
                        0L,
                        java.util.List.of(),
                        java.util.List.of()
                );

        when(
                analyticsService.getSummary(
                        any(LocalDateTime.class),
                        any(LocalDateTime.class),
                        eq(10)
                )
        ).thenReturn(expected);

        ResponseEntity<AnalyticsSummaryResponse> response =
                controller.getSummary(
                        null,
                        null,
                        10
                );

        assertEquals(200, response.getStatusCode().value());
        assertSame(expected, response.getBody());

        verify(
                analyticsService
        ).getSummary(
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                eq(10)
        );
    }

    @Test
    void shouldPassCustomLimit() {

        AnalyticsSummaryResponse expected =
                new AnalyticsSummaryResponse(
                        50L,
                        5L,
                        20.0,
                        40L,
                        java.util.List.of(),
                        java.util.List.of()
                );

        LocalDateTime start =
                LocalDateTime.now().minusDays(1);

        LocalDateTime end =
                LocalDateTime.now();

        when(
                analyticsService.getSummary(
                        start,
                        end,
                        25
                )
        ).thenReturn(expected);

        ResponseEntity<AnalyticsSummaryResponse> response =
                controller.getSummary(
                        start,
                        end,
                        25
                );

        assertEquals(200, response.getStatusCode().value());
        assertSame(expected, response.getBody());

        verify(
                analyticsService
        ).getSummary(
                start,
                end,
                25
        );
    }
}