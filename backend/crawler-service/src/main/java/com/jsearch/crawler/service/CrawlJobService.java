package com.jsearch.crawler.service;

import com.jsearch.crawler.config.CrawlConfig;
import com.jsearch.crawler.entity.CrawlJob;
import com.jsearch.crawler.entity.CrawlStatus;
import com.jsearch.crawler.entity.CrawlUrl;
import com.jsearch.crawler.model.CrawlTask;
import com.jsearch.crawler.model.CrawledPage;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class CrawlJobService {

    public record CrawlOptions(
            Integer maxPages,
            Integer maxDepth,
            Integer maxDomains,
            Boolean sameDomainOnly
    ) {
        public static CrawlOptions defaults() {
            return new CrawlOptions(null, null, null, null);
        }
    }

    private final UrlFilterService urlFilterService;
    private final UrlNormalizer urlNormalizer;
    private final UrlValidator urlValidator;
    private final DomainPolicy domainPolicy;
    private final CrawlConfig crawlConfig;
    private final CrawlFrontierService crawlFrontierService;
    private final CrawlJobStatsService crawlJobStatsService;
    private final CrawlExecutionManager crawlExecutionManager;
    private final ContinuousCrawlWorker continuousCrawlWorker;

    private final ExecutorService asyncJobLauncher =
            Executors.newCachedThreadPool();

    public CrawlJobService(
            UrlFilterService urlFilterService,
            UrlNormalizer urlNormalizer,
            UrlValidator urlValidator,
            DomainPolicy domainPolicy,
            CrawlConfig crawlConfig,
            CrawlFrontierService crawlFrontierService,
            CrawlJobStatsService crawlJobStatsService,
            CrawlExecutionManager crawlExecutionManager,
            ContinuousCrawlWorker continuousCrawlWorker
    ) {
        this.urlFilterService = urlFilterService;
        this.urlNormalizer = urlNormalizer;
        this.urlValidator = urlValidator;
        this.domainPolicy = domainPolicy;
        this.crawlConfig = crawlConfig;
        this.crawlFrontierService = crawlFrontierService;
        this.crawlJobStatsService = crawlJobStatsService;
        this.crawlExecutionManager = crawlExecutionManager;
        this.continuousCrawlWorker = continuousCrawlWorker;
    }

    public List<CrawledPage> crawl(String seedUrl) {
        return crawlSeeds(List.of(seedUrl), CrawlOptions.defaults());
    }

    public CrawlJob startAsyncCrawl(
            List<String> seedUrls,
            CrawlOptions options
    ) {
        List<String> normalizedSeeds = validateAndNormalizeSeeds(seedUrls);
        CrawlJob job = crawlJobStatsService.startJob(normalizedSeeds.get(0));

        asyncJobLauncher.submit(() -> {
            try {
                executeJob(job, normalizedSeeds, options);
            } catch (Exception e) {
                System.err.println("Async crawl job " + job.getId() + " failed: " + e.getMessage());
            }
        });

        return job;
    }

    public List<CrawledPage> crawlSeeds(
            List<String> seedUrls,
            CrawlOptions options
    ) {
        List<String> normalizedSeeds = validateAndNormalizeSeeds(seedUrls);
        CrawlJob job = crawlJobStatsService.startJob(normalizedSeeds.get(0));
        return executeJob(job, normalizedSeeds, options);
    }

    private List<String> validateAndNormalizeSeeds(List<String> seedUrls) {
        if (seedUrls == null || seedUrls.isEmpty()) {
            throw new IllegalArgumentException("At least one seed URL is required");
        }

        List<String> normalizedSeeds = new ArrayList<>();
        for (String rawSeed : seedUrls) {
            if (!urlValidator.isValid(rawSeed)) {
                throw new IllegalArgumentException("Invalid seed URL: " + rawSeed);
            }
            String normalized = urlNormalizer.normalize(rawSeed);
            if (normalized == null || !urlFilterService.isAllowed(normalized)) {
                throw new IllegalArgumentException("Seed URL is not allowed: " + rawSeed);
            }
            if (!normalizedSeeds.contains(normalized)) {
                normalizedSeeds.add(normalized);
            }
        }
        return normalizedSeeds;
    }

    private List<CrawledPage> executeJob(
            CrawlJob job,
            List<String> normalizedSeeds,
            CrawlOptions options
    ) {
        Long jobId = job.getId();
        String primarySeed = normalizedSeeds.get(0);

        int effectiveMaxPages = options != null && options.maxPages() != null && options.maxPages() > 0
                ? options.maxPages()
                : crawlConfig.getMaxPages();
        int effectiveMaxDepth = options != null && options.maxDepth() != null && options.maxDepth() >= 0
                ? options.maxDepth()
                : crawlConfig.getMaxDepth();
        int effectiveMaxDomains = options != null && options.maxDomains() != null
                ? options.maxDomains()
                : crawlConfig.getMaxDomains();
        boolean effectiveSameDomainOnly = options != null && options.sameDomainOnly() != null
                ? options.sameDomainOnly()
                : crawlConfig.isSameDomainOnly();

        System.out.println(
                "Starting crawl job " + jobId
                        + " | seeds=" + normalizedSeeds.size()
                        + " | maxPages=" + effectiveMaxPages
                        + " | maxDepth=" + effectiveMaxDepth
                        + " | maxDomains=" + (effectiveMaxDomains <= 0 ? "unlimited" : effectiveMaxDomains)
        );

        BlockingQueue<CrawlTask> crawlQueue = new LinkedBlockingQueue<>();
        Set<String> visitedUrls = ConcurrentHashMap.newKeySet();
        Set<String> enqueuedUrls = ConcurrentHashMap.newKeySet();
        Set<String> visitedDomains = ConcurrentHashMap.newKeySet();

        for (String seed : normalizedSeeds) {
            String seedDomain = extractDomain(seed);
            if (seedDomain != null) {
                visitedDomains.add(seedDomain);
            }

            CrawlUrl seedCrawlUrl = crawlFrontierService.addUrl(seed, 0, job);
            if (seedCrawlUrl.getStatus() == CrawlStatus.CRAWLED) {
                crawlFrontierService.requeueUrl(seedCrawlUrl.getId());
            }

            if (visitedUrls.add(seed) && enqueuedUrls.add(seed)) {
                crawlQueue.offer(new CrawlTask(seed, 0));
            }
        }

        loadPersistentQueue(jobId, crawlQueue, visitedUrls, enqueuedUrls);

        List<CrawledPage> pages = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger activeTasks = new AtomicInteger(0);
        AtomicInteger crawledPages = new AtomicInteger(0);

        ExecutorService executor = Executors.newFixedThreadPool(crawlConfig.getWorkerCount());
        crawlExecutionManager.register(jobId, executor);

        try {
            ContinuousCrawlWorker.PageDiscoveryHandler pageDiscoveryHandler =
                    (page, crawlJob) -> {
                        pages.add(page);
                        discoverLinks(
                                page,
                                primarySeed,
                                crawlJob,
                                crawlQueue,
                                visitedUrls,
                                enqueuedUrls,
                                visitedDomains,
                                effectiveMaxDepth,
                                effectiveMaxDomains,
                                effectiveSameDomainOnly
                        );
                    };

            for (int i = 0; i < crawlConfig.getWorkerCount(); i++) {
                executor.submit(() ->
                        continuousCrawlWorker.run(
                                jobId,
                                job,
                                crawlQueue,
                                enqueuedUrls,
                                effectiveMaxPages,
                                pageDiscoveryHandler,
                                activeTasks,
                                crawledPages
                        )
                );
            }

            int idleRounds = 0;

            while (!crawlJobStatsService.isCancelled(jobId)) {

                if (crawledPages.get() >= effectiveMaxPages) {
                    System.out.println("Maximum page limit reached for job " + jobId);
                    break;
                }

                loadRetryableQueue(jobId, crawlQueue, enqueuedUrls);

                if (crawlQueue.isEmpty()) {
                    loadPersistentQueue(jobId, crawlQueue, visitedUrls, enqueuedUrls);
                }

                boolean queueEmpty = crawlQueue.isEmpty();
                long queuedCount = crawlFrontierService.countByStatus(jobId, CrawlStatus.QUEUED);
                long crawlingCount = crawlFrontierService.countByStatus(jobId, CrawlStatus.CRAWLING);
                boolean workersActive = activeTasks.get() > 0;
                boolean retryable = !crawlFrontierService.getRetryableUrls(jobId).isEmpty();

                if (!queueEmpty || queuedCount > 0 || crawlingCount > 0 || workersActive || retryable) {
                    idleRounds = 0;
                } else {
                    idleRounds++;
                    if (idleRounds >= 4) {
                        System.out.println("No more crawl work for job " + jobId);
                        break;
                    }
                }

                Thread.sleep(500);
            }

            executor.shutdownNow();
            try {
                executor.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            int pagesCrawled = (int) crawlFrontierService.countByStatus(jobId, CrawlStatus.CRAWLED);
            int pagesFailed = (int) crawlFrontierService.countByStatus(jobId, CrawlStatus.FAILED);
            int pagesQueued = (int) crawlFrontierService.countByStatus(jobId, CrawlStatus.QUEUED);
            int domainsVisited = visitedDomains.size();

            if (crawlJobStatsService.isCancelled(jobId)) {
                return pages;
            }

            crawlJobStatsService.markCompleted(
                    jobId,
                    pagesCrawled,
                    pagesFailed,
                    pagesQueued,
                    domainsVisited
            );

            System.out.println(
                    "Crawl job " + jobId + " completed -> crawled=" + pagesCrawled
                            + ", failed=" + pagesFailed
                            + ", queued=" + pagesQueued
                            + ", domains=" + domainsVisited
            );

            return pages;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            executor.shutdownNow();

            if (crawlJobStatsService.isCancelled(jobId)) {
                return pages;
            }

            markJobFailedFromFrontier(jobId, visitedDomains.size());
            throw new RuntimeException("Crawl job interrupted", e);

        } catch (Exception e) {
            if (!crawlJobStatsService.isCancelled(jobId)) {
                markJobFailedFromFrontier(jobId, visitedDomains.size());
            }
            throw new RuntimeException("Crawl job failed", e);

        } finally {
            crawlExecutionManager.unregister(jobId);
            executor.shutdownNow();
        }
    }

    private void markJobFailedFromFrontier(Long jobId, int domainsVisited) {
        int pagesCrawled = (int) crawlFrontierService.countByStatus(jobId, CrawlStatus.CRAWLED);
        int pagesFailed = (int) crawlFrontierService.countByStatus(jobId, CrawlStatus.FAILED);
        int pagesQueued = (int) crawlFrontierService.countByStatus(jobId, CrawlStatus.QUEUED);
        crawlJobStatsService.markFailed(jobId, pagesCrawled, pagesFailed, pagesQueued, domainsVisited);
    }

    private void loadPersistentQueue(
            Long jobId,
            BlockingQueue<CrawlTask> crawlQueue,
            Set<String> visitedUrls,
            Set<String> enqueuedUrls
    ) {
        List<CrawlUrl> queuedUrls = crawlFrontierService.getQueuedUrls(jobId);

        for (CrawlUrl crawlUrl : queuedUrls) {
            String url = crawlUrl.getUrl();
            visitedUrls.add(url);
            if (enqueuedUrls.add(url)) {
                crawlQueue.offer(new CrawlTask(url, crawlUrl.getDepth()));
            }
        }
    }

    private void loadRetryableQueue(
            Long jobId,
            BlockingQueue<CrawlTask> crawlQueue,
            Set<String> enqueuedUrls
    ) {
        List<CrawlUrl> retryableUrls = crawlFrontierService.getRetryableUrls(jobId);

        for (CrawlUrl crawlUrl : retryableUrls) {
            if (crawlUrl.getStatus() != CrawlStatus.QUEUED) {
                continue;
            }
            if (enqueuedUrls.add(crawlUrl.getUrl())) {
                crawlQueue.offer(new CrawlTask(crawlUrl.getUrl(), crawlUrl.getDepth()));
            }
        }
    }

    private void discoverLinks(
            CrawledPage page,
            String primarySeed,
            CrawlJob job,
            BlockingQueue<CrawlTask> crawlQueue,
            Set<String> visitedUrls,
            Set<String> enqueuedUrls,
            Set<String> visitedDomains,
            int maxDepth,
            int maxDomains,
            boolean sameDomainOnly
    ) {
        if (page.getDepth() >= maxDepth) {
            return;
        }

        int nextDepth = page.getDepth() + 1;

        for (String link : page.getLinks()) {

            if (!urlValidator.isValid(link)) {
                continue;
            }

            String normalized = urlNormalizer.normalize(link);
            if (normalized == null || !urlFilterService.isAllowed(normalized)) {
                continue;
            }

            if (sameDomainOnly && !domainPolicy.isSameDomain(primarySeed, normalized)) {
                continue;
            }

            String domain = extractDomain(normalized);
            if (domain != null) {
                if (!visitedDomains.contains(domain)
                        && maxDomains > 0
                        && visitedDomains.size() >= maxDomains) {
                    continue;
                }
                visitedDomains.add(domain);
            }

            if (!visitedUrls.add(normalized)) {
                continue;
            }

            CrawlUrl crawlUrl = crawlFrontierService.addUrl(normalized, nextDepth, job);

            if (crawlUrl.getStatus() == CrawlStatus.QUEUED && enqueuedUrls.add(normalized)) {
                crawlQueue.offer(new CrawlTask(normalized, nextDepth));
            }
        }
    }

    private String extractDomain(String url) {
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            return host == null ? null : host.toLowerCase();
        } catch (Exception e) {
            return null;
        }
    }
}
