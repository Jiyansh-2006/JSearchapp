package com.jsearch.crawler.model;

import java.util.List;

public class CrawledPage {

    private String url;
    private String title;
    private String content;
    private List<String> links;
    private int depth;

    public CrawledPage() {
    }

    public CrawledPage(
            String url,
            String title,
            String content,
            List<String> links
    ) {
        this.url = url;
        this.title = title;
        this.content = content;
        this.links = links;
    }

    public String getUrl() {
        return url;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public List<String> getLinks() {
        return links;
    }

    public int getDepth() {
        return depth;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setLinks(List<String> links) {
        this.links = links;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }
}