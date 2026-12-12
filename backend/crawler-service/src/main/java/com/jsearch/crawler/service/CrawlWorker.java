package com.jsearch.crawler.service;

import com.jsearch.crawler.client.SearchServiceClient;
import com.jsearch.crawler.config.CrawlConfig;
import com.jsearch.crawler.entity.CrawlUrl;
import com.jsearch.crawler.model.CrawlTask;
import com.jsearch.crawler.model.CrawledPage;
import org.springframework.stereotype.Component;

@Component
public class CrawlWorker {

    private final CrawlService crawlService;
    private final SearchServiceClient searchServiceClient;
    private final CrawlFrontierService crawlFrontierService;
    private final DomainRateLimiter domainRateLimiter;
    private final CrawlConfig crawlConfig;
    private final CrawlJobStatsService crawlJobStatsService;

    public CrawlWorker(
            CrawlService crawlService,
            SearchServiceClient searchServiceClient,
            CrawlFrontierService crawlFrontierService,
            DomainRateLimiter domainRateLimiter,
            CrawlConfig crawlConfig,
            CrawlJobStatsService crawlJobStatsService
    ) {
        this.crawlService = crawlService;
        this.searchServiceClient = searchServiceClient;
        this.crawlFrontierService = crawlFrontierService;
        this.domainRateLimiter = domainRateLimiter;
        this.crawlConfig = crawlConfig;
        this.crawlJobStatsService = crawlJobStatsService;
    }

    public CrawledPage process(
            CrawlTask task,
            CrawlUrl crawlUrl,
            long delayMs,
            Long jobId
    ) throws Exception {

        if (jobId != null && crawlJobStatsService.isCancelled(jobId)) {
            return null;
        }

        if (Thread.currentThread().isInterrupted()) {
            throw new InterruptedException(
                    "Worker interrupted before processing URL"
            );
        }

        try {

            if (jobId != null && crawlJobStatsService.isCancelled(jobId)) {
                return null;
            }

            domainRateLimiter.waitForDomain(
                    task.getUrl(),
                    delayMs
            );

            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException(
                        "Worker interrupted during rate limiting"
                );
            }

            CrawledPage page = crawlService.crawl(task.getUrl());

            /*
             * Non-HTML resource (e.g. PDF/binary/empty response) skipped cleanly.
             */
            if (page == null) {
                crawlFrontierService.markCrawled(crawlUrl);
                return null;
            }

            page.setDepth(task.getDepth());

            if (jobId != null && crawlJobStatsService.isCancelled(jobId)) {
                return null;
            }

            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException(
                        "Worker interrupted before indexing"
                );
            }

            if (page.getContent() != null && !page.getContent().isBlank()) {
                searchServiceClient.indexPage(page);
            }

            crawlFrontierService.markCrawled(crawlUrl);

            return page;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            if (jobId == null || !crawlJobStatsService.isCancelled(jobId)) {
                crawlFrontierService.markFailed(
                        crawlUrl,
                        crawlConfig.getMaxAttempts(),
                        crawlConfig.getInitialRetryDelayMs()
                );
            }

            throw e;

        } catch (Exception e) {

            if ((jobId != null && crawlJobStatsService.isCancelled(jobId))
                    || Thread.currentThread().isInterrupted()) {
                return null;
            }

            System.err.println(
                    Thread.currentThread().getName()
                            + " -> Crawl failed: "
                            + task.getUrl()
                            + " | "
                            + e.getClass().getSimpleName()
                            + " | "
                            + e.getMessage()
            );

            crawlFrontierService.markFailed(
                    crawlUrl,
                    crawlConfig.getMaxAttempts(),
                    crawlConfig.getInitialRetryDelayMs()
            );

            throw e;
        }
    }

    public CrawledPage process(
            CrawlTask task,
            CrawlUrl crawlUrl,
            long delayMs
    ) throws Exception {
        return process(task, crawlUrl, delayMs, null);
    }
}
