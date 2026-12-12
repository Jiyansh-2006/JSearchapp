package com.jsearch.search.controller;

import com.jsearch.search.dto.DocumentCreateRequest;
import com.jsearch.search.entity.Document;
import com.jsearch.search.service.DocumentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(
            DocumentService documentService
    ) {
        this.documentService = documentService;
    }

    @PostMapping
    public ResponseEntity<Document> createDocument(
            @RequestBody DocumentCreateRequest request
    ) {

        Document document =
                documentService.createDocument(
                        request.getUrl(),
                        request.getTitle(),
                        request.getContent()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(document);
    }
}