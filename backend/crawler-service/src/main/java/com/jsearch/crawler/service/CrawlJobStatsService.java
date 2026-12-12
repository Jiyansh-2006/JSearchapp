package com.jsearch.crawler.service;

import com.jsearch.crawler.config.CrawlConfig;
import com.jsearch.crawler.dto.CrawlJobStatsResponse;
import com.jsearch.crawler.entity.CrawlJob;
import com.jsearch.crawler.entity.CrawlJobStatus;
import com.jsearch.crawler.entity.CrawlStatus;
import com.jsearch.crawler.repository.CrawlJobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CrawlJobStatsService {

    private final CrawlJobRepository crawlJobRepository;
    private final CrawlFrontierService crawlFrontierService;
    private final CrawlExecutionManager crawlExecutionManager;
    private final CrawlConfig crawlConfig;

    public CrawlJobStatsService(
            CrawlJobRepository crawlJobRepository,
            CrawlFrontierService crawlFrontierService,
            CrawlExecutionManager crawlExecutionManager,
            CrawlConfig crawlConfig
    ) {
        this.crawlJobRepository = crawlJobRepository;
        this.crawlFrontierService = crawlFrontierService;
        this.crawlExecutionManager = crawlExecutionManager;
        this.crawlConfig = crawlConfig;
    }

    @Transactional
    public CrawlJob startJob(String seedUrl) {

        CrawlJob job = new CrawlJob();

        job.setSeedUrl(seedUrl);
        job.setStatus(CrawlJobStatus.RUNNING);
        job.setStartedAt(LocalDateTime.now());

        job.setPagesCrawled(0);
        job.setPagesFailed(0);
        job.setPagesQueued(0);
        job.setDomainsVisited(0);

        return crawlJobRepository.save(job);
    }

    /*
     * Recover jobs that were RUNNING when the application
     * previously stopped or the Docker container restarted.
     *
     * These jobs no longer have live executor threads.
     */
    @Transactional
    public int recoverInterruptedJobs() {

        List<CrawlJob> runningJobs =
                crawlJobRepository
                        .findByStatusOrderByIdDesc(
                                CrawlJobStatus.RUNNING
                        );

        int recovered = 0;

        for (CrawlJob job : runningJobs) {

            long pagesCrawled =
                    crawlFrontierService.countByStatus(
                            job.getId(),
                            CrawlStatus.CRAWLED
                    );

            long pagesFailed =
                    crawlFrontierService.countByStatus(
                            job.getId(),
                            CrawlStatus.FAILED
                    );

            long pagesQueued =
                    crawlFrontierService.countByStatus(
                            job.getId(),
                            CrawlStatus.QUEUED
                    );

            job.setStatus(CrawlJobStatus.FAILED);
            job.setFinishedAt(LocalDateTime.now());

            job.setPagesCrawled(
                    (int) pagesCrawled
            );

            job.setPagesFailed(
                    (int) pagesFailed
            );

            job.setPagesQueued(
                    (int) pagesQueued
            );

            job.setDomainsVisited(
                    job.getDomainsVisited()
            );

            crawlJobRepository.save(job);

            recovered++;

            System.out.println(
                    "Recovered interrupted crawl job "
                            + job.getId()
                            + " -> FAILED"
            );
        }

        return recovered;
    }

    @Transactional
    public void markCompleted(
            Long jobId,
            int pagesCrawled,
            int pagesFailed,
            int pagesQueued,
            int domainsVisited
    ) {

        CrawlJob job = getJob(jobId);

        if (job.getStatus() == CrawlJobStatus.CANCELLED) {
            return;
        }

        job.setStatus(CrawlJobStatus.COMPLETED);
        job.setFinishedAt(LocalDateTime.now());

        job.setPagesCrawled(pagesCrawled);
        job.setPagesFailed(pagesFailed);
        job.setPagesQueued(pagesQueued);
        job.setDomainsVisited(domainsVisited);

        crawlJobRepository.save(job);
    }

    @Transactional
    public void markFailed(
            Long jobId,
            int pagesCrawled,
            int pagesFailed,
            int pagesQueued,
            int domainsVisited
    ) {

        CrawlJob job = getJob(jobId);

        if (job.getStatus() == CrawlJobStatus.CANCELLED) {
            return;
        }

        job.setStatus(CrawlJobStatus.FAILED);
        job.setFinishedAt(LocalDateTime.now());

        job.setPagesCrawled(pagesCrawled);
        job.setPagesFailed(pagesFailed);
        job.setPagesQueued(pagesQueued);
        job.setDomainsVisited(domainsVisited);

        crawlJobRepository.save(job);
    }

    @Transactional
    public CrawlJob cancelJob(Long jobId) {

        CrawlJob job = getJob(jobId);

        if (job.getStatus() != CrawlJobStatus.RUNNING) {
            throw new IllegalStateException(
                    "Crawl job is not running: " + jobId
            );
        }

        job.setStatus(CrawlJobStatus.CANCELLED);
        job.setFinishedAt(LocalDateTime.now());

        CrawlJob savedJob =
                crawlJobRepository.save(job);

        boolean cancelled =
                crawlExecutionManager.cancel(jobId);

        if (cancelled) {

            System.out.println(
                    "Cancelled active crawl executor for job "
                            + jobId
            );

        } else {

            System.out.println(
                    "No active crawl executor found for job "
                            + jobId
            );
        }

        return savedJob;
    }

    @Transactional(readOnly = true)
    public CrawlJob getJob(Long jobId) {

        return crawlJobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Crawl job not found: " + jobId
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<CrawlJob> getRecentJobs() {

        return crawlJobRepository
                .findTop20ByOrderByIdDesc();
    }

    @Transactional(readOnly = true)
    public boolean isCancelled(Long jobId) {

        CrawlJob job =
                crawlJobRepository.findById(jobId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Crawl job not found: "
                                                + jobId
                                )
                        );

        return job.getStatus()
                == CrawlJobStatus.CANCELLED;
    }

    @Transactional(readOnly = true)
    public CrawlJobStatsResponse getJobStats(
            Long jobId
    ) {

        CrawlJob job =
                crawlJobRepository.findById(jobId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Crawl job not found: "
                                                + jobId
                                )
                        );

        long pagesQueued =
                crawlFrontierService.countByStatus(
                        jobId,
                        CrawlStatus.QUEUED
                );

        long pagesInProgress =
                crawlFrontierService.countByStatus(
                        jobId,
                        CrawlStatus.CRAWLING
                );

        return new CrawlJobStatsResponse(
                job.getId(),
                job.getStatus(),
                job.getPagesCrawled(),
                job.getPagesFailed(),
                pagesQueued,
                pagesInProgress,
                job.getDomainsVisited(),
                crawlConfig.getMaxPages(),
                crawlConfig.getMaxDepth(),
                crawlConfig.getWorkerCount()
        );
    }
}