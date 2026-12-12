package com.jsearch.crawler.controller;

import com.jsearch.crawler.dto.CrawlStatsResponse;
import com.jsearch.crawler.entity.CrawlStatus;
import com.jsearch.crawler.service.CrawlFrontierService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/crawl")
public class CrawlStatsController {

    private final CrawlFrontierService crawlFrontierService;

    public CrawlStatsController(
            CrawlFrontierService crawlFrontierService
    ) {
        this.crawlFrontierService =
                crawlFrontierService;
    }

    @GetMapping("/stats")
    public ResponseEntity<CrawlStatsResponse> stats() {

        CrawlStatsResponse response =
                new CrawlStatsResponse(
                        crawlFrontierService.count(
                                CrawlStatus.QUEUED
                        ),
                        crawlFrontierService.count(
                                CrawlStatus.CRAWLING
                        ),
                        crawlFrontierService.count(
                                CrawlStatus.CRAWLED
                        ),
                        crawlFrontierService.count(
                                CrawlStatus.FAILED
                        )
                );

        return ResponseEntity.ok(response);
    }
}