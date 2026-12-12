package com.jsearch.crawler.service;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DomainTracker {

    private final Set<String> domains =
            ConcurrentHashMap.newKeySet();

    public void clear() {
        domains.clear();
    }

    public boolean addDomain(
            String url,
            int maxDomains
    ) {

        String domain =
                extractDomain(url);

        if (domain == null) {
            return false;
        }

        if (domains.contains(domain)) {
            return true;
        }

        if (domains.size() >= maxDomains) {
            return false;
        }

        return domains.add(domain);
    }

    public boolean contains(
            String url
    ) {

        String domain =
                extractDomain(url);

        return domain != null
                && domains.contains(domain);
    }

    public int size() {
        return domains.size();
    }

    private String extractDomain(
            String url
    ) {

        try {

            URI uri =
                    URI.create(url);

            String host =
                    uri.getHost();

            if (host == null) {
                return null;
            }

            return host.toLowerCase();

        } catch (Exception e) {

            return null;
        }
    }
}