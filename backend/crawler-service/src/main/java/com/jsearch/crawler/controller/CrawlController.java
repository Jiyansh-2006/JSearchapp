package com.jsearch.crawler.controller;

import com.jsearch.crawler.model.CrawledPage;
import com.jsearch.crawler.service.CrawlJobService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/crawl")
public class CrawlController {

    private final CrawlJobService crawlJobService;

    public CrawlController(
            CrawlJobService crawlJobService
    ) {
        this.crawlJobService = crawlJobService;
    }

    /**
     * Start a crawl.
     *
     * Example:
     *
     * GET /v1/crawl?url=https://example.com/
     */
    @GetMapping
    public ResponseEntity<List<CrawledPage>> crawl(
            @RequestParam String url
    ) {

        List<CrawledPage> pages =
                crawlJobService.crawl(url);

        return ResponseEntity.ok(pages);
    }

    /**
     * Simple crawler API availability endpoint.
     *
     * Example:
     *
     * GET /v1/crawl/status
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {

        return ResponseEntity.ok(
                Map.of(
                        "service", "crawler-service",
                        "status", "UP"
                )
        );
    }
}