package com.jsearch.crawler.service;

import com.jsearch.crawler.entity.CrawlJob;
import com.jsearch.crawler.entity.CrawlStatus;
import com.jsearch.crawler.entity.CrawlUrl;
import com.jsearch.crawler.repository.CrawlUrlRepository;
import com.jsearch.crawler.util.HashUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CrawlFrontierService {

    private final CrawlUrlRepository crawlUrlRepository;

    public CrawlFrontierService(
            CrawlUrlRepository crawlUrlRepository
    ) {
        this.crawlUrlRepository = crawlUrlRepository;
    }

    @Transactional
    public CrawlUrl addUrl(
            String url,
            int depth,
            CrawlJob job
    ) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("URL cannot be null or blank");
        }

        if (job == null || job.getId() == null) {
            throw new IllegalArgumentException("Crawl job must have a valid ID");
        }

        String urlHash = HashUtil.sha256(url);

        Optional<CrawlUrl> existing =
                crawlUrlRepository.findByJobIdAndUrlHash(
                        job.getId(),
                        urlHash
                );

        if (existing.isPresent()) {

            CrawlUrl crawlUrl = existing.get();

            if (depth < crawlUrl.getDepth()) {
                crawlUrl.setDepth(depth);
                return crawlUrlRepository.save(crawlUrl);
            }

            return crawlUrl;
        }

        CrawlUrl crawlUrl = new CrawlUrl();

        crawlUrl.setUrl(url);
        crawlUrl.setUrlHash(urlHash);
        crawlUrl.setJob(job);
        crawlUrl.setDepth(depth);
        crawlUrl.setStatus(CrawlStatus.QUEUED);
        crawlUrl.setAttempts(0);

        return crawlUrlRepository.save(crawlUrl);
    }

    @Transactional(readOnly = true)
    public Optional<CrawlUrl> findByJobIdAndUrlHash(
            Long jobId,
            String urlHash
    ) {
        if (jobId == null || urlHash == null || urlHash.isBlank()) {
            return Optional.empty();
        }

        return crawlUrlRepository.findByJobIdAndUrlHash(
                jobId,
                urlHash
        );
    }

    @Transactional(readOnly = true)
    public List<CrawlUrl> getQueuedUrls(
            Long jobId
    ) {
        return crawlUrlRepository
                .findTop100ByJobIdAndStatusAndNextAttemptAtIsNullOrderByIdAsc(
                        jobId,
                        CrawlStatus.QUEUED
                );
    }

    @Transactional(readOnly = true)
    public List<CrawlUrl> getRetryableUrls(
            Long jobId
    ) {
        return crawlUrlRepository
                .findTop100ByJobIdAndStatusAndNextAttemptAtLessThanEqualOrderByIdAsc(
                        jobId,
                        CrawlStatus.QUEUED,
                        LocalDateTime.now()
                );
    }

    @Transactional
    public boolean claimUrl(
            Long id
    ) {
        int updated =
                crawlUrlRepository.claimUrl(
                        id,
                        CrawlStatus.QUEUED,
                        CrawlStatus.CRAWLING,
                        LocalDateTime.now()
                );

        return updated == 1;
    }

    @Transactional
    public CrawlUrl markCrawled(
            CrawlUrl crawlUrl
    ) {
        CrawlUrl target = reloadOrFallback(crawlUrl);
        target.setStatus(CrawlStatus.CRAWLED);
        target.setLastCrawledAt(LocalDateTime.now());
        target.setCrawlStartedAt(null);
        target.setNextAttemptAt(null);

        return crawlUrlRepository.save(target);
    }

    @Transactional
    public CrawlUrl markFailed(
            CrawlUrl crawlUrl,
            int maxAttempts,
            long initialRetryDelayMs
    ) {
        CrawlUrl target = reloadOrFallback(crawlUrl);
        int attempts = Math.max(target.getAttempts(), 1);
        target.setAttempts(attempts);
        target.setCrawlStartedAt(null);

        if (attempts >= maxAttempts) {

            target.setStatus(CrawlStatus.FAILED);
            target.setNextAttemptAt(null);

            System.out.println(
                    "Permanently failed: "
                            + target.getUrl()
                            + " after "
                            + attempts
                            + " attempts"
            );

            return crawlUrlRepository.save(target);
        }

        long multiplier =
                1L << Math.max(0, attempts - 1);

        long retryDelayMs =
                Math.max(1000L, initialRetryDelayMs * multiplier);

        target.setStatus(CrawlStatus.QUEUED);

        target.setNextAttemptAt(
                LocalDateTime.now()
                        .plus(Duration.ofMillis(retryDelayMs))
        );

        System.out.println(
                "Retry scheduled: "
                        + target.getUrl()
                        + " in "
                        + retryDelayMs
                        + " ms"
        );

        return crawlUrlRepository.save(target);
    }

    private CrawlUrl reloadOrFallback(CrawlUrl crawlUrl) {
        if (crawlUrl.getId() != null) {
            return crawlUrlRepository.findById(crawlUrl.getId())
                    .orElse(crawlUrl);
        }
        return crawlUrl;
    }

    @Transactional
    public int recoverStaleCrawls(
            long timeoutMinutes
    ) {
        LocalDateTime cutoff =
                LocalDateTime.now()
                        .minusMinutes(timeoutMinutes);

        return crawlUrlRepository.recoverStaleCrawls(
                CrawlStatus.CRAWLING,
                CrawlStatus.QUEUED,
                cutoff
        );
    }

    @Transactional(readOnly = true)
    public long countByStatus(
            Long jobId,
            CrawlStatus status
    ) {
        return crawlUrlRepository.countByJobIdAndStatus(
                jobId,
                status
        );
    }

    @Transactional
    public void requeueUrl(
            Long id
    ) {
        CrawlUrl crawlUrl =
                crawlUrlRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Crawl URL not found: " + id
                                )
                        );

        crawlUrl.setStatus(CrawlStatus.QUEUED);
        crawlUrl.setNextAttemptAt(null);
        crawlUrl.setCrawlStartedAt(null);

        crawlUrlRepository.save(crawlUrl);
    }

    @Transactional(readOnly = true)
    public long count(
            CrawlStatus status
    ) {
        return crawlUrlRepository.countByStatus(status);
    }
}
