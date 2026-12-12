package com.jsearch.crawler.service;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;

@Component
public class CrawlExecutionManager {

    private final Map<Long, ExecutorService> activeExecutors =
            new ConcurrentHashMap<>();

    /*
     * Register an executor for a running crawl job.
     */
    public void register(
            Long jobId,
            ExecutorService executor
    ) {

        activeExecutors.put(
                jobId,
                executor
        );
    }

    /*
     * Remove executor after job finishes.
     */
    public void unregister(
            Long jobId
    ) {

        activeExecutors.remove(jobId);
    }

    /*
     * Interrupt active workers for a job.
     */
    public boolean cancel(
            Long jobId
    ) {

        ExecutorService executor =
                activeExecutors.get(jobId);

        if (executor == null) {
            return false;
        }

        /*
         * Interrupt currently running workers
         * and prevent new tasks from starting.
         */
        executor.shutdownNow();

        return true;
    }

    /*
     * Check whether a job currently has
     * an active executor.
     */
    public boolean isRunning(
            Long jobId
    ) {

        return activeExecutors.containsKey(jobId);
    }
}