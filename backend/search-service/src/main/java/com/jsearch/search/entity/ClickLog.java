package com.jsearch.search.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "click_logs",
        indexes = {
                @Index(name = "idx_click_logs_query_log_id", columnList = "query_log_id"),
                @Index(name = "idx_click_logs_document_id", columnList = "document_id"),
                @Index(name = "idx_click_logs_clicked_at", columnList = "clicked_at")
        }
)
public class ClickLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "query_log_id", nullable = false)
    private QueryLog queryLog;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @Column(nullable = false)
    private Integer position;

    @Column(name = "clicked_at", nullable = false)
    private LocalDateTime clickedAt;

    public ClickLog() {
    }

    public Long getId() {
        return id;
    }

    public QueryLog getQueryLog() {
        return queryLog;
    }

    public Document getDocument() {
        return document;
    }

    public Integer getPosition() {
        return position;
    }

    public LocalDateTime getClickedAt() {
        return clickedAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setQueryLog(QueryLog queryLog) {
        this.queryLog = queryLog;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }

    public void setClickedAt(LocalDateTime clickedAt) {
        this.clickedAt = clickedAt;
    }
}