package com.jsearch.search.dto;

import java.util.List;

public class SearchResponse {

    private String query;
    private long totalResults;
    private long tookMs;
    private List<SearchResult> results;

    /*
     * ID of the individual query_logs record
     * created for this search request.
     *
     * This is used later by click tracking.
     */
    private Long queryLogId;

    public SearchResponse() {
    }

    public SearchResponse(
            String query,
            long totalResults,
            long tookMs,
            List<SearchResult> results) {

        this.query = query;
        this.totalResults = totalResults;
        this.tookMs = tookMs;
        this.results = results;
    }

    public SearchResponse(
            String query,
            long totalResults,
            long tookMs,
            List<SearchResult> results,
            Long queryLogId) {

        this.query = query;
        this.totalResults = totalResults;
        this.tookMs = tookMs;
        this.results = results;
        this.queryLogId = queryLogId;
    }

    public String getQuery() {
        return query;
    }

    public long getTotalResults() {
        return totalResults;
    }

    public long getTookMs() {
        return tookMs;
    }

    public List<SearchResult> getResults() {
        return results;
    }

    public Long getQueryLogId() {
        return queryLogId;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public void setTotalResults(long totalResults) {
        this.totalResults = totalResults;
    }

    public void setTookMs(long tookMs) {
        this.tookMs = tookMs;
    }

    public void setResults(List<SearchResult> results) {
        this.results = results;
    }

    public void setQueryLogId(Long queryLogId) {
        this.queryLogId = queryLogId;
    }
}