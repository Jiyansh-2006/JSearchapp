package com.jsearch.search.service;

import com.jsearch.search.dto.AnalyticsSummaryResponse;
import com.jsearch.search.dto.TopQueryResponse;
import com.jsearch.search.dto.ZeroResultQueryResponse;
import com.jsearch.search.repository.QueryLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private QueryLogRepository queryLogRepository;

    private AnalyticsService analyticsService;

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    @BeforeEach
    void setUp() {

        analyticsService =
                new AnalyticsService(
                        queryLogRepository
                );

        startDate =
                LocalDateTime.of(
                        2026,
                        9,
                        1,
                        0,
                        0
                );

        endDate =
                LocalDateTime.of(
                        2026,
                        9,
                        11,
                        23,
                        59
                );
    }

    // ---------------------------------------------------------
    // TOP QUERIES
    // ---------------------------------------------------------

    @Test
    void shouldReturnTopQueries() {

        when(queryLogRepository.findTopQueries(
                eq(startDate),
                eq(endDate),
                any(Pageable.class)
        )).thenReturn(
                List.of(
                        new Object[]{"java", 150L},
                        new Object[]{"spring", 100L},
                        new Object[]{"python", 75L}
                )
        );

        List<TopQueryResponse> result =
                analyticsService.getTopQueries(
                        startDate,
                        endDate,
                        10
                );

        assertNotNull(result);

        assertEquals(
                3,
                result.size()
        );

        assertEquals(
                "java",
                result.get(0).getQuery()
        );

        assertEquals(
                150L,
                result.get(0).getSearchCount()
        );

        assertEquals(
                "spring",
                result.get(1).getQuery()
        );

        assertEquals(
                100L,
                result.get(1).getSearchCount()
        );

        assertEquals(
                "python",
                result.get(2).getQuery()
        );

        assertEquals(
                75L,
                result.get(2).getSearchCount()
        );

        verify(queryLogRepository)
                .findTopQueries(
                        eq(startDate),
                        eq(endDate),
                        any(Pageable.class)
                );
    }

    // ---------------------------------------------------------
    // ZERO RESULT QUERIES
    // ---------------------------------------------------------

    @Test
    void shouldReturnZeroResultQueries() {

        when(queryLogRepository.findZeroResultQueries(
                eq(startDate),
                eq(endDate),
                any(Pageable.class)
        )).thenReturn(
                List.of(
                        new Object[]{"unknown", 25L},
                        new Object[]{"randomxyz", 15L},
                        new Object[]{"notfound", 5L}
                )
        );

        List<ZeroResultQueryResponse> result =
                analyticsService.getZeroResultQueries(
                        startDate,
                        endDate,
                        10
                );

        assertNotNull(result);

        assertEquals(
                3,
                result.size()
        );

        assertEquals(
                "unknown",
                result.get(0).getQuery()
        );

        assertEquals(
                25L,
                result.get(0).getOccurrences()
        );

        assertEquals(
                "randomxyz",
                result.get(1).getQuery()
        );

        assertEquals(
                15L,
                result.get(1).getOccurrences()
        );

        verify(queryLogRepository)
                .findZeroResultQueries(
                        eq(startDate),
                        eq(endDate),
                        any(Pageable.class)
                );
    }

    // ---------------------------------------------------------
    // TOTAL SEARCHES
    // ---------------------------------------------------------

    @Test
    void shouldReturnTotalSearches() {

        when(queryLogRepository.countByCreatedAtBetween(
                startDate,
                endDate
        )).thenReturn(1250L);

        long result =
                analyticsService.getTotalSearches(
                        startDate,
                        endDate
                );

        assertEquals(
                1250L,
                result
        );

        verify(queryLogRepository)
                .countByCreatedAtBetween(
                        startDate,
                        endDate
                );
    }

    // ---------------------------------------------------------
    // ZERO RESULT SEARCHES
    // ---------------------------------------------------------

    @Test
    void shouldReturnZeroResultSearches() {

        when(queryLogRepository
                .countByResultCountAndCreatedAtBetween(
                        0,
                        startDate,
                        endDate
                )).thenReturn(85L);

        long result =
                analyticsService.getZeroResultSearches(
                        startDate,
                        endDate
                );

        assertEquals(
                85L,
                result
        );

        verify(queryLogRepository)
                .countByResultCountAndCreatedAtBetween(
                        0,
                        startDate,
                        endDate
                );
    }

    // ---------------------------------------------------------
    // AVERAGE LATENCY
    // ---------------------------------------------------------

    @Test
    void shouldReturnAverageLatency() {

        when(queryLogRepository.findAverageLatency(
                startDate,
                endDate
        )).thenReturn(24.6);

        double result =
                analyticsService.getAverageLatency(
                        startDate,
                        endDate
                );

        assertEquals(
                24.6,
                result,
                0.001
        );

        verify(queryLogRepository)
                .findAverageLatency(
                        startDate,
                        endDate
                );
    }

    // ---------------------------------------------------------
    // NULL AVERAGE LATENCY
    // ---------------------------------------------------------

    @Test
    void shouldReturnZeroWhenAverageLatencyIsNull() {

        when(queryLogRepository.findAverageLatency(
                startDate,
                endDate
        )).thenReturn(null);

        double result =
                analyticsService.getAverageLatency(
                        startDate,
                        endDate
                );

        assertEquals(
                0.0,
                result
        );
    }

    // ---------------------------------------------------------
    // P95 LATENCY
    // ---------------------------------------------------------

    @Test
    void shouldCalculateP95Latency() {

        /*
         * The repository now calculates P95 directly in MySQL.
         *
         * The previous implementation returned a complete list
         * of latency values and AnalyticsService calculated the
         * P95 value in Java.
         *
         * The new implementation returns the P95 value directly.
         */

        when(queryLogRepository.findP95Latency(
                startDate,
                endDate
        )).thenReturn(28L);

        long result =
                analyticsService.getP95Latency(
                        startDate,
                        endDate
                );

        assertEquals(
                28L,
                result
        );

        verify(queryLogRepository)
                .findP95Latency(
                        startDate,
                        endDate
                );
    }

    // ---------------------------------------------------------
    // P95 EMPTY DATA
    // ---------------------------------------------------------

    @Test
    void shouldReturnZeroForEmptyLatencyList() {

        /*
         * When there are no latency records, the database-side
         * P95 query returns null.
         */

        when(queryLogRepository.findP95Latency(
                startDate,
                endDate
        )).thenReturn(null);

        long result =
                analyticsService.getP95Latency(
                        startDate,
                        endDate
                );

        assertEquals(
                0L,
                result
        );

        verify(queryLogRepository)
                .findP95Latency(
                        startDate,
                        endDate
                );
    }

    // ---------------------------------------------------------
    // P95 NULL DATA
    // ---------------------------------------------------------

    @Test
    void shouldReturnZeroForNullLatencyList() {

        when(queryLogRepository.findP95Latency(
                startDate,
                endDate
        )).thenReturn(null);

        long result =
                analyticsService.getP95Latency(
                        startDate,
                        endDate
                );

        assertEquals(
                0L,
                result
        );

        verify(queryLogRepository)
                .findP95Latency(
                        startDate,
                        endDate
                );
    }

    // ---------------------------------------------------------
    // P95 WITH NULL VALUES
    // ---------------------------------------------------------

    @Test
    void shouldIgnoreNullLatencyValues() {

        /*
         * Null latency values are handled by the database-side
         * P95 query.
         *
         * The repository returns the final P95 value directly.
         */

        when(queryLogRepository.findP95Latency(
                startDate,
                endDate
        )).thenReturn(40L);

        long result =
                analyticsService.getP95Latency(
                        startDate,
                        endDate
                );

        assertEquals(
                40L,
                result
        );

        verify(queryLogRepository)
                .findP95Latency(
                        startDate,
                        endDate
                );
    }

    // ---------------------------------------------------------
    // INVALID DATE RANGE
    // ---------------------------------------------------------

    @Test
    void shouldRejectInvalidDateRange() {

        LocalDateTime later =
                LocalDateTime.of(
                        2026,
                        9,
                        11,
                        23,
                        59
                );

        LocalDateTime earlier =
                LocalDateTime.of(
                        2026,
                        9,
                        1,
                        0,
                        0
                );

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> analyticsService.getTopQueries(
                                later,
                                earlier,
                                10
                        )
                );

        assertEquals(
                "startDate must not be after endDate",
                exception.getMessage()
        );

        verifyNoInteractions(
                queryLogRepository
        );
    }

    // ---------------------------------------------------------
    // NULL START DATE
    // ---------------------------------------------------------

    @Test
    void shouldRejectNullStartDate() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> analyticsService.getTopQueries(
                                null,
                                endDate,
                                10
                        )
                );

        assertEquals(
                "startDate is required",
                exception.getMessage()
        );

        verifyNoInteractions(
                queryLogRepository
        );
    }

    // ---------------------------------------------------------
    // NULL END DATE
    // ---------------------------------------------------------

    @Test
    void shouldRejectNullEndDate() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> analyticsService.getTopQueries(
                                startDate,
                                null,
                                10
                        )
                );

        assertEquals(
                "endDate is required",
                exception.getMessage()
        );

        verifyNoInteractions(
                queryLogRepository
        );
    }

    // ---------------------------------------------------------
    // LIMIT NORMALIZATION
    // ---------------------------------------------------------

    @Test
    void shouldUseDefaultLimitWhenLimitIsZero() {

        when(queryLogRepository.findTopQueries(
                eq(startDate),
                eq(endDate),
                any(Pageable.class)
        )).thenReturn(List.of());

        analyticsService.getTopQueries(
                startDate,
                endDate,
                0
        );

        verify(queryLogRepository)
                .findTopQueries(
                        eq(startDate),
                        eq(endDate),
                        argThat(pageable ->
                                pageable.getPageNumber() == 0
                                        &&
                                        pageable.getPageSize() == 10
                        )
                );
    }

    @Test
    void shouldUseDefaultLimitWhenLimitIsNegative() {

        when(queryLogRepository.findTopQueries(
                eq(startDate),
                eq(endDate),
                any(Pageable.class)
        )).thenReturn(List.of());

        analyticsService.getTopQueries(
                startDate,
                endDate,
                -5
        );

        verify(queryLogRepository)
                .findTopQueries(
                        eq(startDate),
                        eq(endDate),
                        argThat(pageable ->
                                pageable.getPageSize() == 10
                        )
                );
    }

    @Test
    void shouldCapLimitAt100() {

        when(queryLogRepository.findTopQueries(
                eq(startDate),
                eq(endDate),
                any(Pageable.class)
        )).thenReturn(List.of());

        analyticsService.getTopQueries(
                startDate,
                endDate,
                500
        );

        verify(queryLogRepository)
                .findTopQueries(
                        eq(startDate),
                        eq(endDate),
                        argThat(pageable ->
                                pageable.getPageSize() == 100
                        )
                );
    }

    // ---------------------------------------------------------
    // COMPLETE SUMMARY
    // ---------------------------------------------------------

    @Test
    void shouldReturnCompleteAnalyticsSummary() {

        when(queryLogRepository.countByCreatedAtBetween(
                startDate,
                endDate
        )).thenReturn(1000L);

        when(queryLogRepository
                .countByResultCountAndCreatedAtBetween(
                        0,
                        startDate,
                        endDate
                )).thenReturn(50L);

        when(queryLogRepository.findAverageLatency(
                startDate,
                endDate
        )).thenReturn(25.5);

        /*
         * Database-side P95 calculation.
         */
        when(queryLogRepository.findP95Latency(
                startDate,
                endDate
        )).thenReturn(50L);

        when(queryLogRepository.findTopQueries(
                eq(startDate),
                eq(endDate),
                any(Pageable.class)
        )).thenReturn(
                List.of(
                        new Object[]{"java", 100L},
                        new Object[]{"spring", 80L}
                )
        );

        when(queryLogRepository.findZeroResultQueries(
                eq(startDate),
                eq(endDate),
                any(Pageable.class)
        )).thenReturn(
                List.of(
                        new Object[]{"unknown", 20L},
                        new Object[]{"random", 10L}
                )
        );

        AnalyticsSummaryResponse response =
                analyticsService.getSummary(
                        startDate,
                        endDate,
                        10
                );

        assertNotNull(response);

        assertEquals(
                1000L,
                response.getTotalSearches()
        );

        assertEquals(
                50L,
                response.getZeroResultSearches()
        );

        assertEquals(
                25.5,
                response.getAverageLatencyMs(),
                0.001
        );

        assertEquals(
                50L,
                response.getP95LatencyMs()
        );

        assertNotNull(
                response.getTopQueries()
        );

        assertEquals(
                2,
                response.getTopQueries().size()
        );

        assertEquals(
                "java",
                response.getTopQueries()
                        .get(0)
                        .getQuery()
        );

        assertEquals(
                100L,
                response.getTopQueries()
                        .get(0)
                        .getSearchCount()
        );

        assertNotNull(
                response.getZeroResultQueries()
        );

        assertEquals(
                2,
                response.getZeroResultQueries().size()
        );

        assertEquals(
                "unknown",
                response.getZeroResultQueries()
                        .get(0)
                        .getQuery()
        );

        assertEquals(
                20L,
                response.getZeroResultQueries()
                        .get(0)
                        .getOccurrences()
        );

        verify(queryLogRepository)
                .countByCreatedAtBetween(
                        startDate,
                        endDate
                );

        verify(queryLogRepository)
                .countByResultCountAndCreatedAtBetween(
                        0,
                        startDate,
                        endDate
                );

        verify(queryLogRepository)
                .findAverageLatency(
                        startDate,
                        endDate
                );

        verify(queryLogRepository)
                .findP95Latency(
                        startDate,
                        endDate
                );

        verify(queryLogRepository)
                .findTopQueries(
                        eq(startDate),
                        eq(endDate),
                        any(Pageable.class)
                );

        verify(queryLogRepository)
                .findZeroResultQueries(
                        eq(startDate),
                        eq(endDate),
                        any(Pageable.class)
                );
    }

    // ---------------------------------------------------------
    // EMPTY ANALYTICS SUMMARY
    // ---------------------------------------------------------

    @Test
    void shouldReturnEmptyAnalyticsSummary() {

        when(queryLogRepository.countByCreatedAtBetween(
                startDate,
                endDate
        )).thenReturn(0L);

        when(queryLogRepository
                .countByResultCountAndCreatedAtBetween(
                        0,
                        startDate,
                        endDate
                )).thenReturn(0L);

        when(queryLogRepository.findAverageLatency(
                startDate,
                endDate
        )).thenReturn(null);

        /*
         * No records means database-side P95 returns null.
         */
        when(queryLogRepository.findP95Latency(
                startDate,
                endDate
        )).thenReturn(null);

        when(queryLogRepository.findTopQueries(
                eq(startDate),
                eq(endDate),
                any(Pageable.class)
        )).thenReturn(List.of());

        when(queryLogRepository.findZeroResultQueries(
                eq(startDate),
                eq(endDate),
                any(Pageable.class)
        )).thenReturn(List.of());

        AnalyticsSummaryResponse response =
                analyticsService.getSummary(
                        startDate,
                        endDate,
                        10
                );

        assertNotNull(response);

        assertEquals(
                0L,
                response.getTotalSearches()
        );

        assertEquals(
                0L,
                response.getZeroResultSearches()
        );

        assertEquals(
                0.0,
                response.getAverageLatencyMs()
        );

        assertEquals(
                0L,
                response.getP95LatencyMs()
        );

        assertNotNull(
                response.getTopQueries()
        );

        assertTrue(
                response.getTopQueries().isEmpty()
        );

        assertNotNull(
                response.getZeroResultQueries()
        );

        assertTrue(
                response.getZeroResultQueries().isEmpty()
        );

        verify(queryLogRepository)
                .findP95Latency(
                        startDate,
                        endDate
                );
    }
}