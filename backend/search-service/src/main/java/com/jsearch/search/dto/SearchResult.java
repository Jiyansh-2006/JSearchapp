package com.jsearch.search.dto;

public class SearchResult {

    private Long id;
    private String title;
    private String url;
    private String snippet;
    private double score;
    private String highlightedSnippet;

    public SearchResult() {
    }

    public SearchResult(
            Long id,
            String title,
            String url,
            String snippet,
            double score
    ) {
        this.id = id;
        this.title = title;
        this.url = url;
        this.snippet = snippet;
        this.score = score;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getUrl() {
        return url;
    }

    public String getSnippet() {
        return snippet;
    }

    public double getScore() {
        return score;
    }

    public String getHighlightedSnippet() {
        return highlightedSnippet;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setSnippet(String snippet) {
        this.snippet = snippet;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public void setHighlightedSnippet(
            String highlightedSnippet
    ) {
        this.highlightedSnippet =
                highlightedSnippet;
    }
}