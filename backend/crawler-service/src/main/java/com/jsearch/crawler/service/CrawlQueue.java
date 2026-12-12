package com.jsearch.crawler.service;

import com.jsearch.crawler.model.CrawlTask;
import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

@Component
public class CrawlQueue {

    private final BlockingQueue<CrawlTask> queue =
            new LinkedBlockingQueue<>();

    public void add(CrawlTask task) {
        if (task != null &&
                task.getUrl() != null &&
                !task.getUrl().isBlank()) {

            queue.offer(task);
        }
    }

    public CrawlTask take() throws InterruptedException {
        return queue.take();
    }

    /**
     * Waits for a task for the specified amount of time.
     * Returns null if no task becomes available.
     */
    public CrawlTask poll(long timeout, TimeUnit unit)
            throws InterruptedException {

        return queue.poll(timeout, unit);
    }

    public int size() {
        return queue.size();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public void clear() {
        queue.clear();
    }
}