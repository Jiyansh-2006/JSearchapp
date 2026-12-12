package com.jsearch.crawler.dto;

import java.util.List;

public record CrawlJobRequest(
        String seedUrl,
        List<String> seedUrls,
        String topic,
        Integer maxPages,
        Integer maxDepth,
        Integer maxDomains,
        Boolean sameDomainOnly
) {
}
