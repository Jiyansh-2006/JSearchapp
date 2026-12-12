package com.jsearch.search.controller;

import com.jsearch.search.service.IndexingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/admin/index")
public class ReindexController {

    private final IndexingService indexingService;

    public ReindexController(
            IndexingService indexingService
    ) {
        this.indexingService = indexingService;
    }

    @PostMapping("/rebuild")
    public ResponseEntity<String> rebuildIndex() {

        indexingService.reindexAll();

        return ResponseEntity.ok(
                "Search index rebuilt successfully"
        );
    }
}