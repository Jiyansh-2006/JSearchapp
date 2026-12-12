package com.jsearch.search.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "documents",
        indexes = {
                @Index(name = "idx_documents_url_hash", columnList = "url_hash"),
                @Index(name = "idx_documents_crawled_at", columnList = "crawled_at")
        }
)
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(name = "url_hash", nullable = false, length = 64, unique = true)
    private String urlHash;

    @Column(length = 500)
    private String title;

    @Column(
            nullable = false,
            columnDefinition = "LONGTEXT"
    )
    private String content;

    @Column(name = "crawled_at", nullable = false)
    private LocalDateTime crawledAt;

    @Column(nullable = false, length = 64, unique = true)
    private String checksum;

    public Document() {
    }

    public Long getId() {
        return id;
    }

    public String getUrl() {
        return url;
    }

    public String getUrlHash() {
        return urlHash;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCrawledAt() {
        return crawledAt;
    }

    public String getChecksum() {
        return checksum;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setUrlHash(String urlHash) {
        this.urlHash = urlHash;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setCrawledAt(LocalDateTime crawledAt) {
        this.crawledAt = crawledAt;
    }

    public void setChecksum(String checksum) {
        this.checksum = checksum;
    }
}