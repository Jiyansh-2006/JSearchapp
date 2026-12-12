package com.jsearch.search.dto;

public class ZeroResultQueryResponse {

    private String query;
    private long occurrences;

    public ZeroResultQueryResponse() {}

    public ZeroResultQueryResponse(
            String query,
            long occurrences
    ) {
        this.query = query;
        this.occurrences = occurrences;
    }

    public String getQuery() {
        return query;
    }

    public long getOccurrences() {
        return occurrences;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public void setOccurrences(long occurrences) {
        this.occurrences = occurrences;
    }
}