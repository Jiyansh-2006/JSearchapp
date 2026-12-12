package com.jsearch.search.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "search_queries",
        indexes = {
                @Index(
                        name = "idx_search_queries_query",
                        columnList = "query"
                ),
                @Index(
                        name = "idx_search_queries_count",
                        columnList = "search_count"
                )
        }
)
public class SearchQuery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            nullable = false,
            length = 500,
            unique = true
    )
    private String query;

    @Column(
            name = "search_count",
            nullable = false
    )
    private Long searchCount = 1L;

    @Column(
            name = "last_searched_at",
            nullable = false
    )
    private LocalDateTime lastSearchedAt;

    public SearchQuery() {
    }

    public Long getId() {
        return id;
    }

    public String getQuery() {
        return query;
    }

    public Long getSearchCount() {
        return searchCount;
    }

    public LocalDateTime getLastSearchedAt() {
        return lastSearchedAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public void setSearchCount(Long searchCount) {
        this.searchCount = searchCount;
    }

    public void setLastSearchedAt(
            LocalDateTime lastSearchedAt
    ) {
        this.lastSearchedAt = lastSearchedAt;
    }
}