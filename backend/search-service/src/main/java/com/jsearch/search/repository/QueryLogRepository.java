package com.jsearch.search.repository;

import com.jsearch.search.entity.QueryLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface QueryLogRepository extends JpaRepository<QueryLog, Long> {

    // -------------------------------------------------------
    // TOP SEARCHED QUERIES
    // -------------------------------------------------------

    @Query("""
            SELECT q.queryText, COUNT(q)
            FROM QueryLog q
            WHERE q.createdAt BETWEEN :startDate AND :endDate
            GROUP BY q.queryText
            ORDER BY COUNT(q) DESC
            """)
    List<Object[]> findTopQueries(
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable
    );

    // -------------------------------------------------------
    // ZERO RESULT QUERIES
    // -------------------------------------------------------

    @Query("""
            SELECT q.queryText, COUNT(q)
            FROM QueryLog q
            WHERE q.resultCount = 0
              AND q.createdAt BETWEEN :startDate AND :endDate
            GROUP BY q.queryText
            ORDER BY COUNT(q) DESC
            """)
    List<Object[]> findZeroResultQueries(
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable
    );

    // -------------------------------------------------------
    // AVERAGE LATENCY
    // -------------------------------------------------------

    @Query("""
            SELECT AVG(q.latencyMs)
            FROM QueryLog q
            WHERE q.createdAt BETWEEN :startDate AND :endDate
            """)
    Double findAverageLatency(
            LocalDateTime startDate,
            LocalDateTime endDate
    );

    // -------------------------------------------------------
    // P95 LATENCY
    //
    // MySQL 8+ window-function implementation.
    //
    // Returns only the latency value at the nearest-rank
    // 95th percentile instead of loading every latency into
    // Java.
    // -------------------------------------------------------

    @Query(value = """
            SELECT latency_ms
            FROM (
                SELECT
                    latency_ms,
                    ROW_NUMBER() OVER (
                        ORDER BY latency_ms ASC
                    ) AS row_number_value,
                    COUNT(*) OVER () AS total_rows
                FROM query_logs
                WHERE created_at BETWEEN :startDate AND :endDate
            ) ranked
            WHERE row_number_value =
                  CEIL(0.95 * total_rows)
            LIMIT 1
            """, nativeQuery = true)
    Long findP95Latency(
            LocalDateTime startDate,
            LocalDateTime endDate
    );

    // -------------------------------------------------------
    // LEGACY RAW LATENCIES
    //
    // Kept for backward compatibility with existing code/tests.
    // The AnalyticsService no longer needs to use this method.
    // -------------------------------------------------------

    @Query("""
            SELECT q.latencyMs
            FROM QueryLog q
            WHERE q.createdAt BETWEEN :startDate AND :endDate
            ORDER BY q.latencyMs ASC
            """)
    List<Long> findLatencies(
            LocalDateTime startDate,
            LocalDateTime endDate
    );

    // -------------------------------------------------------
    // TOTAL SEARCHES
    // -------------------------------------------------------

    long countByCreatedAtBetween(
            LocalDateTime startDate,
            LocalDateTime endDate
    );

    // -------------------------------------------------------
    // ZERO RESULT SEARCHES
    // -------------------------------------------------------

    long countByResultCountAndCreatedAtBetween(
            Integer resultCount,
            LocalDateTime startDate,
            LocalDateTime endDate
    );
}