package com.jsearch.crawler.dto;

import com.jsearch.crawler.entity.CrawlJobStatus;

public class CrawlJobStatsResponse {

    private Long jobId;
    private CrawlJobStatus status;

    private int pagesCrawled;
    private int pagesFailed;
    private long pagesQueued;
    private long pagesInProgress;
    private int domainsVisited;

    private int maxPages;
    private int maxDepth;
    private int workerCount;

    public CrawlJobStatsResponse() {
    }

    public CrawlJobStatsResponse(
            Long jobId,
            CrawlJobStatus status,
            int pagesCrawled,
            int pagesFailed,
            long pagesQueued,
            long pagesInProgress,
            int domainsVisited,
            int maxPages,
            int maxDepth,
            int workerCount
    ) {
        this.jobId = jobId;
        this.status = status;
        this.pagesCrawled = pagesCrawled;
        this.pagesFailed = pagesFailed;
        this.pagesQueued = pagesQueued;
        this.pagesInProgress = pagesInProgress;
        this.domainsVisited = domainsVisited;
        this.maxPages = maxPages;
        this.maxDepth = maxDepth;
        this.workerCount = workerCount;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public CrawlJobStatus getStatus() {
        return status;
    }

    public void setStatus(CrawlJobStatus status) {
        this.status = status;
    }

    public int getPagesCrawled() {
        return pagesCrawled;
    }

    public void setPagesCrawled(int pagesCrawled) {
        this.pagesCrawled = pagesCrawled;
    }

    public int getPagesFailed() {
        return pagesFailed;
    }

    public void setPagesFailed(int pagesFailed) {
        this.pagesFailed = pagesFailed;
    }

    public long getPagesQueued() {
        return pagesQueued;
    }

    public void setPagesQueued(long pagesQueued) {
        this.pagesQueued = pagesQueued;
    }

    public long getPagesInProgress() {
        return pagesInProgress;
    }

    public void setPagesInProgress(long pagesInProgress) {
        this.pagesInProgress = pagesInProgress;
    }

    public int getDomainsVisited() {
        return domainsVisited;
    }

    public void setDomainsVisited(int domainsVisited) {
        this.domainsVisited = domainsVisited;
    }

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

    public int getWorkerCount() {
        return workerCount;
    }

    public void setWorkerCount(int workerCount) {
        this.workerCount = workerCount;
    }
}