package com.jsearch.search.dto;

import java.util.List;

public class AnalyticsSummaryResponse {

    private long totalSearches;

    private long zeroResultSearches;

    private double averageLatencyMs;

    private long p95LatencyMs;

    private List<TopQueryResponse> topQueries;

    private List<ZeroResultQueryResponse> zeroResultQueries;

    public AnalyticsSummaryResponse() {}

    public AnalyticsSummaryResponse(
            long totalSearches,
            long zeroResultSearches,
            double averageLatencyMs,
            long p95LatencyMs,
            List<TopQueryResponse> topQueries,
            List<ZeroResultQueryResponse> zeroResultQueries
    ) {

        this.totalSearches = totalSearches;
        this.zeroResultSearches = zeroResultSearches;
        this.averageLatencyMs = averageLatencyMs;
        this.p95LatencyMs = p95LatencyMs;
        this.topQueries = topQueries;
        this.zeroResultQueries = zeroResultQueries;
    }

    public long getTotalSearches() {
        return totalSearches;
    }

    public void setTotalSearches(long totalSearches) {
        this.totalSearches = totalSearches;
    }

    public long getZeroResultSearches() {
        return zeroResultSearches;
    }

    public void setZeroResultSearches(long zeroResultSearches) {
        this.zeroResultSearches = zeroResultSearches;
    }

    public double getAverageLatencyMs() {
        return averageLatencyMs;
    }

    public void setAverageLatencyMs(double averageLatencyMs) {
        this.averageLatencyMs = averageLatencyMs;
    }

    public long getP95LatencyMs() {
        return p95LatencyMs;
    }

    public void setP95LatencyMs(long p95LatencyMs) {
        this.p95LatencyMs = p95LatencyMs;
    }

    public List<TopQueryResponse> getTopQueries() {
        return topQueries;
    }

    public void setTopQueries(List<TopQueryResponse> topQueries) {
        this.topQueries = topQueries;
    }

    public List<ZeroResultQueryResponse> getZeroResultQueries() {
        return zeroResultQueries;
    }

    public void setZeroResultQueries(
            List<ZeroResultQueryResponse> zeroResultQueries
    ) {
        this.zeroResultQueries = zeroResultQueries;
    }
}