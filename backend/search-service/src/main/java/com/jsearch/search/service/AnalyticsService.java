package com.jsearch.search.service;

import com.jsearch.search.dto.AnalyticsSummaryResponse;
import com.jsearch.search.dto.TopQueryResponse;
import com.jsearch.search.dto.ZeroResultQueryResponse;
import com.jsearch.search.repository.QueryLogRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AnalyticsService {

    private final QueryLogRepository queryLogRepository;

    public AnalyticsService(QueryLogRepository queryLogRepository) {
        this.queryLogRepository = queryLogRepository;
    }

    // ---------------------------------------------------------
    // TOP SEARCHED QUERIES
    // ---------------------------------------------------------

    public List<TopQueryResponse> getTopQueries(
            LocalDateTime startDate,
            LocalDateTime endDate,
            int limit
    ) {

        validateDateRange(startDate, endDate);

        int safeLimit = normalizeLimit(limit);

        List<Object[]> rows =
                queryLogRepository.findTopQueries(
                        startDate,
                        endDate,
                        PageRequest.of(0, safeLimit)
                );

        List<TopQueryResponse> result =
                new ArrayList<>();

        for (Object[] row : rows) {

            if (row == null || row.length < 2) {
                continue;
            }

            String query =
                    row[0] == null
                            ? ""
                            : row[0].toString();

            long count =
                    toLong(row[1]);

            result.add(
                    new TopQueryResponse(
                            query,
                            count
                    )
            );
        }

        return result;
    }

    // ---------------------------------------------------------
    // ZERO RESULT QUERIES
    // ---------------------------------------------------------

    public List<ZeroResultQueryResponse> getZeroResultQueries(
            LocalDateTime startDate,
            LocalDateTime endDate,
            int limit
    ) {

        validateDateRange(startDate, endDate);

        int safeLimit = normalizeLimit(limit);

        List<Object[]> rows =
                queryLogRepository.findZeroResultQueries(
                        startDate,
                        endDate,
                        PageRequest.of(0, safeLimit)
                );

        List<ZeroResultQueryResponse> result =
                new ArrayList<>();

        for (Object[] row : rows) {

            if (row == null || row.length < 2) {
                continue;
            }

            String query =
                    row[0] == null
                            ? ""
                            : row[0].toString();

            long occurrences =
                    toLong(row[1]);

            result.add(
                    new ZeroResultQueryResponse(
                            query,
                            occurrences
                    )
            );
        }

        return result;
    }

    // ---------------------------------------------------------
    // TOTAL SEARCHES
    // ---------------------------------------------------------

    public long getTotalSearches(
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {

        validateDateRange(startDate, endDate);

        return queryLogRepository.countByCreatedAtBetween(
                startDate,
                endDate
        );
    }

    // ---------------------------------------------------------
    // ZERO RESULT SEARCHES
    // ---------------------------------------------------------

    public long getZeroResultSearches(
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {

        validateDateRange(startDate, endDate);

        return queryLogRepository
                .countByResultCountAndCreatedAtBetween(
                        0,
                        startDate,
                        endDate
                );
    }

    // ---------------------------------------------------------
    // AVERAGE LATENCY
    // ---------------------------------------------------------

    public double getAverageLatency(
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {

        validateDateRange(startDate, endDate);

        Double average =
                queryLogRepository.findAverageLatency(
                        startDate,
                        endDate
                );

        if (average == null) {
            return 0.0;
        }

        return Math.max(average, 0.0);
    }

    // ---------------------------------------------------------
    // P95 LATENCY
    // ---------------------------------------------------------

    public long getP95Latency(
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {

        validateDateRange(startDate, endDate);

        Long p95 =
                queryLogRepository.findP95Latency(
                        startDate,
                        endDate
                );

        if (p95 == null) {
            return 0L;
        }

        return Math.max(p95, 0L);
    }

    // ---------------------------------------------------------
    // COMPLETE ANALYTICS SUMMARY
    // ---------------------------------------------------------

    public AnalyticsSummaryResponse getSummary(
            LocalDateTime startDate,
            LocalDateTime endDate,
            int limit
    ) {

        validateDateRange(startDate, endDate);

        long totalSearches =
                getTotalSearches(
                        startDate,
                        endDate
                );

        long zeroResultSearches =
                getZeroResultSearches(
                        startDate,
                        endDate
                );

        double averageLatency =
                getAverageLatency(
                        startDate,
                        endDate
                );

        long p95Latency =
                getP95Latency(
                        startDate,
                        endDate
                );

        List<TopQueryResponse> topQueries =
                getTopQueries(
                        startDate,
                        endDate,
                        limit
                );

        List<ZeroResultQueryResponse> zeroResultQueries =
                getZeroResultQueries(
                        startDate,
                        endDate,
                        limit
                );

        return new AnalyticsSummaryResponse(
                totalSearches,
                zeroResultSearches,
                averageLatency,
                p95Latency,
                topQueries,
                zeroResultQueries
        );
    }

    // ---------------------------------------------------------
    // VALIDATION
    // ---------------------------------------------------------

    private void validateDateRange(
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {

        if (startDate == null) {
            throw new IllegalArgumentException(
                    "startDate is required"
            );
        }

        if (endDate == null) {
            throw new IllegalArgumentException(
                    "endDate is required"
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "startDate must not be after endDate"
            );
        }
    }

    // ---------------------------------------------------------
    // LIMIT NORMALIZATION
    // ---------------------------------------------------------

    private int normalizeLimit(int limit) {

        if (limit <= 0) {
            return 10;
        }

        /*
         * Prevent excessively large analytics queries.
         */
        return Math.min(
                limit,
                100
        );
    }

    // ---------------------------------------------------------
    // OBJECT → LONG CONVERSION
    // ---------------------------------------------------------

    private long toLong(Object value) {

        if (value == null) {
            return 0L;
        }

        if (value instanceof Number number) {
            return number.longValue();
        }

        try {
            return Long.parseLong(
                    value.toString()
            );
        } catch (NumberFormatException exception) {
            return 0L;
        }
    }
}