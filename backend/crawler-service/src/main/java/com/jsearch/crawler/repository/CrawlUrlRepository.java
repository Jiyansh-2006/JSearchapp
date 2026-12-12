package com.jsearch.crawler.repository;

import com.jsearch.crawler.entity.CrawlStatus;
import com.jsearch.crawler.entity.CrawlUrl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CrawlUrlRepository
        extends JpaRepository<CrawlUrl, Long> {

    Optional<CrawlUrl> findByJobIdAndUrlHash(
            Long jobId,
            String urlHash
    );

    List<CrawlUrl>
    findTop100ByJobIdAndStatusAndNextAttemptAtIsNullOrderByIdAsc(
            Long jobId,
            CrawlStatus status
    );

    List<CrawlUrl>
    findTop100ByJobIdAndStatusAndNextAttemptAtLessThanEqualOrderByIdAsc(
            Long jobId,
            CrawlStatus status,
            LocalDateTime now
    );

    long countByJobIdAndStatus(
            Long jobId,
            CrawlStatus status
    );

    @Modifying
    @Query("""
        UPDATE CrawlUrl c
        SET c.status = :crawlingStatus,
            c.attempts = c.attempts + 1,
            c.crawlStartedAt = :startedAt
        WHERE c.id = :id
          AND c.status = :queuedStatus
        """)
    int claimUrl(
            @Param("id") Long id,
            @Param("queuedStatus") CrawlStatus queuedStatus,
            @Param("crawlingStatus") CrawlStatus crawlingStatus,
            @Param("startedAt") LocalDateTime startedAt
    );

    @Modifying
    @Query("""
        UPDATE CrawlUrl c
        SET c.status = :queuedStatus,
            c.nextAttemptAt = NULL,
            c.crawlStartedAt = NULL
        WHERE c.status = :crawlingStatus
          AND c.crawlStartedAt IS NOT NULL
          AND c.crawlStartedAt < :cutoff
        """)
    int recoverStaleCrawls(
            @Param("crawlingStatus") CrawlStatus crawlingStatus,
            @Param("queuedStatus") CrawlStatus queuedStatus,
            @Param("cutoff") LocalDateTime cutoff
    );

    @Modifying
    @Query("""
        UPDATE CrawlUrl c
        SET c.status = :queuedStatus,
            c.nextAttemptAt = NULL,
            c.crawlStartedAt = NULL
        WHERE c.status = :crawlingStatus
        """)
    int recoverAllCrawlingUrls(
            @Param("crawlingStatus") CrawlStatus crawlingStatus,
            @Param("queuedStatus") CrawlStatus queuedStatus
    );

    long countByStatus(
            CrawlStatus status
    );
}