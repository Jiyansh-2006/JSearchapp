package com.jsearch.crawler.dto;

public class CrawlStatsResponse {

    private long queued;
    private long crawling;
    private long crawled;
    private long failed;

    public CrawlStatsResponse(
            long queued,
            long crawling,
            long crawled,
            long failed
    ) {
        this.queued = queued;
        this.crawling = crawling;
        this.crawled = crawled;
        this.failed = failed;
    }

    public long getQueued() {
        return queued;
    }

    public long getCrawling() {
        return crawling;
    }

    public long getCrawled() {
        return crawled;
    }

    public long getFailed() {
        return failed;
    }
}