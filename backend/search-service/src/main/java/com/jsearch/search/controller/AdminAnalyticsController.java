package com.jsearch.search.controller;

import com.jsearch.search.dto.AnalyticsSummaryResponse;
import com.jsearch.search.service.AnalyticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/v1/admin/analytics")
public class AdminAnalyticsController {

    private final AnalyticsService analyticsService;

    public AdminAnalyticsController(
            AnalyticsService analyticsService
    ) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/summary")
    public ResponseEntity<AnalyticsSummaryResponse> getSummary(

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endDate,

            @RequestParam(defaultValue = "10")
            int limit
    ) {

        /*
         * If no date range is supplied, use the last 7 days.
         */
        LocalDateTime effectiveEnd =
                endDate != null
                        ? endDate
                        : LocalDateTime.now();

        LocalDateTime effectiveStart =
                startDate != null
                        ? startDate
                        : effectiveEnd.minusDays(7);

        AnalyticsSummaryResponse response =
                analyticsService.getSummary(
                        effectiveStart,
                        effectiveEnd,
                        limit
                );

        return ResponseEntity.ok(response);
    }
}