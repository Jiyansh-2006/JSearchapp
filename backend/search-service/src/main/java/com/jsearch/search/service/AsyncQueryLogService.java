package com.jsearch.search.service;

import com.jsearch.search.entity.QueryLog;
import com.jsearch.search.repository.QueryLogRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AsyncQueryLogService {

    private final QueryLogRepository queryLogRepository;

    public AsyncQueryLogService(
            QueryLogRepository queryLogRepository
    ) {
        this.queryLogRepository = queryLogRepository;
    }

    /**
     * Finalizes an existing query log asynchronously.
     *
     * The initial query_logs row is created synchronously so that
     * the generated ID can be returned to the frontend and later
     * used by click tracking.
     */
    @Async("queryLogTaskExecutor")
    @Transactional
    public void finalizeQueryLog(
            Long queryLogId,
            long resultCount,
            long latencyMs
    ) {

        if (queryLogId == null) {
            return;
        }

        try {

            QueryLog queryLog =
                    queryLogRepository.findById(queryLogId)
                            .orElse(null);

            if (queryLog == null) {
                return;
            }

            queryLog.setResultCount(
                    (int) Math.min(
                            Math.max(resultCount, 0),
                            Integer.MAX_VALUE
                    )
            );

            queryLog.setLatencyMs(
                    Math.max(latencyMs, 0)
            );

            queryLogRepository.save(queryLog);

        } catch (Exception ignored) {

            /*
             * Analytics must never affect the actual search.
             *
             * If asynchronous finalization fails, the search
             * request has already completed successfully.
             */
        }
    }
}