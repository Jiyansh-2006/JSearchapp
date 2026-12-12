package com.jsearch.search.controller;

import com.jsearch.search.entity.ClickLog;
import com.jsearch.search.service.ClickLogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/v1/clicks")
public class ClickLogController {

    private final ClickLogService clickLogService;

    public ClickLogController(ClickLogService clickLogService) {
        this.clickLogService = clickLogService;
    }

    @PostMapping
    public ResponseEntity<ClickResponse> recordClick(
            @RequestBody ClickRequest request) {

        return recordClick(
                request.queryLogId(),
                request.documentId(),
                request.position()
        );
    }

    /*
     * Backward-compatible method used by existing unit tests.
     */
    public ResponseEntity<ClickResponse> recordClick(
            Long queryLogId,
            Long documentId,
            Integer position) {

        ClickLog clickLog = clickLogService.recordClick(
                queryLogId,
                documentId,
                position
        );

        ClickResponse response = new ClickResponse(
                clickLog.getId(),
                queryLogId,
                documentId,
                position,
                clickLog.getClickedAt()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    public record ClickRequest(
            Long queryLogId,
            Long documentId,
            Integer position
    ) {
    }

    public record ClickResponse(
            Long id,
            Long queryLogId,
            Long documentId,
            Integer position,
            LocalDateTime clickedAt
    ) {
    }
}