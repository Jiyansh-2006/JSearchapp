package com.jsearch.crawler.controller;

import com.jsearch.crawler.dto.CrawlJobRequest;
import com.jsearch.crawler.dto.CrawlJobStatsResponse;
import com.jsearch.crawler.entity.CrawlJob;
import com.jsearch.crawler.service.CrawlJobService;
import com.jsearch.crawler.service.CrawlJobStatsService;
import com.jsearch.crawler.service.OpenWebSeedService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/v1/crawl/jobs")
public class CrawlJobController {

    private final CrawlJobStatsService crawlJobStatsService;
    private final CrawlJobService crawlJobService;
    private final OpenWebSeedService openWebSeedService;

    public CrawlJobController(
            CrawlJobStatsService crawlJobStatsService,
            CrawlJobService crawlJobService,
            OpenWebSeedService openWebSeedService
    ) {
        this.crawlJobStatsService = crawlJobStatsService;
        this.crawlJobService = crawlJobService;
        this.openWebSeedService = openWebSeedService;
    }

    @PostMapping
    public ResponseEntity<CrawlJob> startJob(
            @RequestBody CrawlJobRequest request
    ) {
        List<String> seeds = new ArrayList<>();
        if (request.seedUrls() != null) {
            for (String u : request.seedUrls()) {
                if (u != null && !u.isBlank()) {
                    seeds.add(u.trim());
                }
            }
        }
        if (request.seedUrl() != null && !request.seedUrl().isBlank()) {
            seeds.add(request.seedUrl().trim());
        }
        if (seeds.isEmpty()) {
            seeds.addAll(openWebSeedService.discoverSeeds(request.topic()));
        }

        CrawlJobService.CrawlOptions options = new CrawlJobService.CrawlOptions(
                request.maxPages(),
                request.maxDepth(),
                request.maxDomains(),
                request.sameDomainOnly()
        );

        CrawlJob job = crawlJobService.startAsyncCrawl(seeds, options);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(job);
    }

    @PostMapping("/open-web")
    public ResponseEntity<CrawlJob> startOpenWebJob(
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) Integer maxPages,
            @RequestParam(required = false) Integer maxDepth
    ) {
        List<String> seeds = openWebSeedService.discoverSeeds(topic);
        CrawlJobService.CrawlOptions options = new CrawlJobService.CrawlOptions(
                maxPages != null ? maxPages : 60,
                maxDepth != null ? maxDepth : 2,
                0,
                false
        );

        CrawlJob job = crawlJobService.startAsyncCrawl(seeds, options);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(job);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CrawlJob> getJob(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                crawlJobStatsService.getJob(id)
        );
    }

    @GetMapping
    public ResponseEntity<List<CrawlJob>> getRecentJobs() {
        return ResponseEntity.ok(
                crawlJobStatsService.getRecentJobs()
        );
    }

    @GetMapping("/{id}/stats")
    public ResponseEntity<CrawlJobStatsResponse> getJobStats(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                crawlJobStatsService.getJobStats(id)
        );
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<CrawlJob> cancelJob(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                crawlJobStatsService.cancelJob(id)
        );
    }
}
