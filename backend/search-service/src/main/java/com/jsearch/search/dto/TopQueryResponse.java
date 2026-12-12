package com.jsearch.search.dto;

public class TopQueryResponse {

    private String query;
    private long searchCount;

    public TopQueryResponse() {}

    public TopQueryResponse(String query, long searchCount) {
        this.query = query;
        this.searchCount = searchCount;
    }

    public String getQuery() {
        return query;
    }

    public long getSearchCount() {
        return searchCount;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public void setSearchCount(long searchCount) {
        this.searchCount = searchCount;
    }
}