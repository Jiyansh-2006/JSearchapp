package com.jsearch.search.service;

import com.jsearch.search.entity.ClickLog;
import com.jsearch.search.entity.Document;
import com.jsearch.search.entity.QueryLog;
import com.jsearch.search.repository.ClickLogRepository;
import com.jsearch.search.repository.DocumentRepository;
import com.jsearch.search.repository.QueryLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClickLogService {

    private final ClickLogRepository clickLogRepository;
    private final QueryLogRepository queryLogRepository;
    private final DocumentRepository documentRepository;

    public ClickLogService(
            ClickLogRepository clickLogRepository,
            QueryLogRepository queryLogRepository,
            DocumentRepository documentRepository) {

        this.clickLogRepository = clickLogRepository;
        this.queryLogRepository = queryLogRepository;
        this.documentRepository = documentRepository;
    }

    @Transactional
    public ClickLog recordClick(
            Long queryLogId,
            Long documentId,
            Integer position) {

        if (queryLogId == null) {
            throw new IllegalArgumentException("queryLogId is required");
        }

        if (documentId == null) {
            throw new IllegalArgumentException("documentId is required");
        }

        if (position == null || position < 1) {
            throw new IllegalArgumentException(
                    "position must be greater than or equal to 1"
            );
        }

        QueryLog queryLog = queryLogRepository.findById(queryLogId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Query log not found: " + queryLogId
                        )
                );

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Document not found: " + documentId
                        )
                );

        ClickLog clickLog = new ClickLog();

        clickLog.setQueryLog(queryLog);
        clickLog.setDocument(document);
        clickLog.setPosition(position);
        clickLog.setClickedAt(
                java.time.LocalDateTime.now()
        );

        return clickLogRepository.save(clickLog);
    }
}