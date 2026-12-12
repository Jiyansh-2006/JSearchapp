package com.jsearch.crawler.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "crawl_jobs",
        indexes = {
                @Index(name = "idx_crawl_jobs_status", columnList = "status"),
                @Index(name = "idx_crawl_jobs_started_at", columnList = "started_at")
        }
)
public class CrawlJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "seed_url", nullable = false, length = 2048)
    private String seedUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CrawlJobStatus status = CrawlJobStatus.RUNNING;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    @Column(name = "pages_crawled", nullable = false)
    private int pagesCrawled = 0;

    @Column(name = "pages_failed", nullable = false)
    private int pagesFailed = 0;

    @Column(name = "pages_queued", nullable = false)
    private int pagesQueued = 0;

    @Column(name = "domains_visited", nullable = false)
    private int domainsVisited = 0;

    public CrawlJob() {
    }

    @PrePersist
    public void onCreate() {
        if (startedAt == null) {
            startedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSeedUrl() {
        return seedUrl;
    }

    public void setSeedUrl(String seedUrl) {
        this.seedUrl = seedUrl;
    }

    public CrawlJobStatus getStatus() {
        return status;
    }

    public void setStatus(CrawlJobStatus status) {
        this.status = status;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(LocalDateTime finishedAt) {
        this.finishedAt = finishedAt;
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

    public int getPagesQueued() {
        return pagesQueued;
    }

    public void setPagesQueued(int pagesQueued) {
        this.pagesQueued = pagesQueued;
    }

    public int getDomainsVisited() {
        return domainsVisited;
    }

    public void setDomainsVisited(int domainsVisited) {
        this.domainsVisited = domainsVisited;
    }
}