package com.jsearch.crawler.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "crawl_urls",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_crawl_urls_job_url_hash",
                        columnNames = {"job_id", "url_hash"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_crawl_urls_status",
                        columnList = "status"
                ),
                @Index(
                        name = "idx_crawl_urls_crawl_started",
                        columnList = "crawl_started_at"
                ),
                @Index(
                        name = "idx_crawl_urls_job_id",
                        columnList = "job_id"
                ),
                @Index(
                        name = "idx_crawl_urls_url_hash",
                        columnList = "url_hash"
                )
        }
)
public class CrawlUrl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            nullable = false,
            length = 2048
    )
    private String url;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 20
    )
    private CrawlStatus status = CrawlStatus.QUEUED;

    @Column(nullable = false)
    private int depth = 0;

    @Column(nullable = false)
    private int attempts = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "job_id",
            nullable = false
    )
    private CrawlJob job;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "crawl_started_at")
    private LocalDateTime crawlStartedAt;

    @Column(name = "last_crawled_at")
    private LocalDateTime lastCrawledAt;

    @Column(name = "next_attempt_at")
    private LocalDateTime nextAttemptAt;

    @Column(
            name = "url_hash",
            nullable = false,
            length = 64
    )
    private String urlHash;

    public CrawlUrl() {
    }

    @PrePersist
    public void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public CrawlStatus getStatus() {
        return status;
    }

    public void setStatus(CrawlStatus status) {
        this.status = status;
    }

    public int getDepth() {
        return depth;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public CrawlJob getJob() {
        return job;
    }

    public void setJob(CrawlJob job) {
        this.job = job;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCrawlStartedAt() {
        return crawlStartedAt;
    }

    public void setCrawlStartedAt(LocalDateTime crawlStartedAt) {
        this.crawlStartedAt = crawlStartedAt;
    }

    public LocalDateTime getLastCrawledAt() {
        return lastCrawledAt;
    }

    public void setLastCrawledAt(LocalDateTime lastCrawledAt) {
        this.lastCrawledAt = lastCrawledAt;
    }

    public LocalDateTime getNextAttemptAt() {
        return nextAttemptAt;
    }

    public void setNextAttemptAt(LocalDateTime nextAttemptAt) {
        this.nextAttemptAt = nextAttemptAt;
    }

    public String getUrlHash() {
        return urlHash;
    }

    public void setUrlHash(String urlHash) {
        this.urlHash = urlHash;
    }
}