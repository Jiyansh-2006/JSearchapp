package com.jsearch.crawler.model;

import com.jsearch.crawler.model.CrawlTask;
import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class CrawlTask {

    private final String url;
    private final int depth;

    public CrawlTask(
            String url,
            int depth
    ) {
        this.url = url;
        this.depth = depth;
    }

    public String getUrl() {
        return url;
    }

    public int getDepth() {
        return depth;
    }
}

