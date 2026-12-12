package com.jsearch.search.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "query_logs",
        indexes = {
                @Index(name = "idx_query_logs_created_at", columnList = "created_at"),
                @Index(name = "idx_query_logs_user_id", columnList = "user_id"),
                @Index(name = "idx_query_logs_query_text", columnList = "query_text")
        }
)
public class QueryLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "query_text", nullable = false, length = 1000)
    private String queryText;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "result_count", nullable = false)
    private Integer resultCount = 0;

    @Column(name = "latency_ms", nullable = false)
    private Long latencyMs;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public QueryLog() {
    }

    public Long getId() {
        return id;
    }

    public String getQueryText() {
        return queryText;
    }

    public User getUser() {
        return user;
    }

    public Integer getResultCount() {
        return resultCount;
    }

    public Long getLatencyMs() {
        return latencyMs;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setQueryText(String queryText) {
        this.queryText = queryText;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setResultCount(Integer resultCount) {
        this.resultCount = resultCount;
    }

    public void setLatencyMs(Long latencyMs) {
        this.latencyMs = latencyMs;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}