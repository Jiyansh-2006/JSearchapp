package com.jsearch.crawler.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "crawl")
public class CrawlConfig {

    private int maxPages = 100;

    private int maxDepth = 3;

    private long delayMs = 400;

    private int workerCount = 5;

    private int maxAttempts = 3;

    private long initialRetryDelayMs = 30000;

    private boolean sameDomainOnly = false;

    /*
     * 0 or negative means unlimited domains (open-web crawl).
     */
    private int maxDomains = 0;

    public int getMaxPages() {
        return maxPages;
    }

    public void setMaxPages(int maxPages) {
        this.maxPages = maxPages;
    }

    public int getMaxDepth() {
        return maxDepth;
    }

    public void setMaxDepth(int maxDepth) {
        this.maxDepth = maxDepth;
    }

    public long getDelayMs() {
        return delayMs;
    }

    public void setDelayMs(long delayMs) {
        this.delayMs = delayMs;
    }

    public int getWorkerCount() {
        return workerCount;
    }

    public void setWorkerCount(int workerCount) {
        this.workerCount = workerCount;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public long getInitialRetryDelayMs() {
        return initialRetryDelayMs;
    }

    public void setInitialRetryDelayMs(
            long initialRetryDelayMs
    ) {
        this.initialRetryDelayMs =
                initialRetryDelayMs;
    }

    public boolean isSameDomainOnly() {
        return sameDomainOnly;
    }

    public void setSameDomainOnly(
            boolean sameDomainOnly
    ) {
        this.sameDomainOnly =
                sameDomainOnly;
    }

    public int getMaxDomains() {
        return maxDomains;
    }

    public void setMaxDomains(
            int maxDomains
    ) {
        this.maxDomains =
                maxDomains;
    }
}
