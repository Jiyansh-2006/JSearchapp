package com.jsearch.crawler.service;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CrawlRecoveryService {

    private final CrawlFrontierService crawlFrontierService;
    private final CrawlJobStatsService crawlJobStatsService;

    public CrawlRecoveryService(
            CrawlFrontierService crawlFrontierService,
            CrawlJobStatsService crawlJobStatsService
    ) {
        this.crawlFrontierService = crawlFrontierService;
        this.crawlJobStatsService = crawlJobStatsService;
    }

    /**
     * Runs after the complete Spring application has started.
     *
     * Any job that was RUNNING before a JVM/container restart
     * no longer has live worker threads, so it must not remain
     * permanently stuck in RUNNING state.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void recoverInterruptedJobsOnStartup() {

        System.out.println(
                "=============================================="
        );

        System.out.println(
                "Starting crawler startup recovery..."
        );

        try {

            int recoveredJobs =
                    crawlJobStatsService
                            .recoverInterruptedJobs();

            int recoveredUrls =
                    crawlFrontierService
                            .recoverStaleCrawls(0);

            System.out.println(
                    "Startup crawl recovery completed."
            );

            System.out.println(
                    "Recovered jobs: "
                            + recoveredJobs
            );

            System.out.println(
                    "Recovered URLs: "
                            + recoveredUrls
            );

        } catch (Exception e) {

            System.err.println(
                    "Startup crawl recovery FAILED."
            );

            e.printStackTrace();

        } finally {

            System.out.println(
                    "=============================================="
            );
        }
    }

    /**
     * Recover URLs that become stuck in CRAWLING while
     * the JVM itself is still alive.
     *
     * Runs every 60 seconds.
     */
    @Scheduled(fixedDelay = 60_000)
    public void recoverStaleCrawls() {

        try {

            int recovered =
                    crawlFrontierService
                            .recoverStaleCrawls(10);

            if (recovered > 0) {

                System.out.println(
                        "Recovered "
                                + recovered
                                + " stale crawl URL(s)."
                );
            }

        } catch (Exception e) {

            System.err.println(
                    "Scheduled crawl recovery failed: "
                            + e.getMessage()
            );
        }
    }
}