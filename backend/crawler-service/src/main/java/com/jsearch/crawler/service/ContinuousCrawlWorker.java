package com.jsearch.crawler.service;

import com.jsearch.crawler.config.CrawlConfig;
import com.jsearch.crawler.entity.CrawlJob;
import com.jsearch.crawler.entity.CrawlStatus;
import com.jsearch.crawler.entity.CrawlUrl;
import com.jsearch.crawler.model.CrawlTask;
import com.jsearch.crawler.model.CrawledPage;
import com.jsearch.crawler.util.HashUtil;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class ContinuousCrawlWorker {

    private final CrawlFrontierService crawlFrontierService;
    private final CrawlWorker crawlWorker;
    private final CrawlJobStatsService crawlJobStatsService;
    private final CrawlConfig crawlConfig;

    public ContinuousCrawlWorker(
            CrawlFrontierService crawlFrontierService,
            CrawlWorker crawlWorker,
            CrawlJobStatsService crawlJobStatsService,
            CrawlConfig crawlConfig
    ) {
        this.crawlFrontierService = crawlFrontierService;
        this.crawlWorker = crawlWorker;
        this.crawlJobStatsService = crawlJobStatsService;
        this.crawlConfig = crawlConfig;
    }

    public void run(
            Long jobId,
            CrawlJob job,
            BlockingQueue<CrawlTask> crawlQueue,
            Set<String> enqueuedUrls,
            int maxPages,
            PageDiscoveryHandler pageDiscoveryHandler,
            AtomicInteger activeTasks,
            AtomicInteger crawledPages
    ) {

        String thread = Thread.currentThread().getName();

        System.out.println(
                thread + " -> Continuous worker started for job " + jobId
        );

        while (!Thread.currentThread().isInterrupted()
                && !crawlJobStatsService.isCancelled(jobId)) {

            try {

                if (crawledPages.get() >= maxPages) {
                    break;
                }

                CrawlTask task = crawlQueue.poll(500, TimeUnit.MILLISECONDS);

                if (task == null) {
                    loadRetryableQueue(jobId, crawlQueue, enqueuedUrls);
                    continue;
                }

                enqueuedUrls.remove(task.getUrl());

                if (crawlJobStatsService.isCancelled(jobId)) {
                    break;
                }

                activeTasks.incrementAndGet();

                try {

                    CrawlUrl crawlUrl = findFrontierUrl(jobId, task.getUrl());

                    if (crawlUrl == null) {
                        System.err.println(
                                thread + " -> Frontier URL not found: "
                                        + task.getUrl()
                                        + " | jobId=" + jobId
                        );
                        continue;
                    }

                    if (crawlUrl.getStatus() != CrawlStatus.QUEUED) {
                        continue;
                    }

                    boolean claimed = crawlFrontierService.claimUrl(crawlUrl.getId());
                    if (!claimed) {
                        continue;
                    }

                    CrawledPage page = crawlWorker.process(
                            task,
                            crawlUrl,
                            crawlConfig.getDelayMs(),
                            jobId
                    );

                    if (page != null) {
                        int total = crawledPages.incrementAndGet();
                        System.out.println(
                                thread + " -> Successfully crawled: "
                                        + task.getUrl()
                                        + " | total=" + total
                        );

                        if (!crawlJobStatsService.isCancelled(jobId)
                                && total < maxPages) {
                            pageDiscoveryHandler.discover(page, job);
                        }
                    }

                } finally {
                    activeTasks.decrementAndGet();
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                System.err.println(
                        thread + " -> Worker error for job " + jobId
                                + " | " + e.getClass().getSimpleName()
                                + ": " + e.getMessage()
                );
            }
        }

        System.out.println(
                thread + " -> Continuous worker stopped for job " + jobId
        );
    }

    private CrawlUrl findFrontierUrl(Long jobId, String url) {
        return crawlFrontierService
                .findByJobIdAndUrlHash(jobId, HashUtil.sha256(url))
                .orElse(null);
    }

    private void loadRetryableQueue(
            Long jobId,
            BlockingQueue<CrawlTask> crawlQueue,
            Set<String> enqueuedUrls
    ) {
        if (crawlJobStatsService.isCancelled(jobId)) {
            return;
        }

        for (CrawlUrl crawlUrl : crawlFrontierService.getRetryableUrls(jobId)) {
            if (crawlJobStatsService.isCancelled(jobId)) {
                return;
            }

            if (crawlUrl.getStatus() != CrawlStatus.QUEUED) {
                continue;
            }

            if (enqueuedUrls.add(crawlUrl.getUrl())) {
                crawlQueue.offer(new CrawlTask(crawlUrl.getUrl(), crawlUrl.getDepth()));
            }
        }
    }

    @FunctionalInterface
    public interface PageDiscoveryHandler {
        void discover(CrawledPage page, CrawlJob job);
    }
}
