package com.jsearch.crawler.service;

import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DomainRateLimiter {

    private final Map<String, Object> domainLocks =
            new ConcurrentHashMap<>();

    private final Map<String, Long> lastRequestTime =
            new ConcurrentHashMap<>();

    /**
     * Wait until this domain is allowed to receive
     * another request, serialized per domain so concurrent
     * workers don't burst the same host.
     */
    public void waitForDomain(
            String url,
            long delayMs
    ) throws InterruptedException {

        if (delayMs <= 0) {
            return;
        }

        String domain = extractDomain(url);
        if (domain == null) {
            return;
        }

        Object lock = domainLocks.computeIfAbsent(domain, d -> new Object());

        synchronized (lock) {
            long now = System.currentTimeMillis();
            Long lastRequest = lastRequestTime.get(domain);

            if (lastRequest != null) {
                long elapsed = now - lastRequest;
                long remaining = delayMs - elapsed;
                if (remaining > 0) {
                    Thread.sleep(remaining);
                }
            }

            lastRequestTime.put(domain, System.currentTimeMillis());
        }
    }

    private String extractDomain(
            String url
    ) {

        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            return host == null ? null : host.toLowerCase();
        } catch (Exception e) {
            return null;
        }
    }
}
