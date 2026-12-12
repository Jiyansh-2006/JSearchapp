package com.jsearch.crawler.service;

import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VisitedUrlService {

    private final Set<String> visitedUrls =
            ConcurrentHashMap.newKeySet();

    public boolean markIfNew(String url) {
        return visitedUrls.add(url);
    }

    public boolean hasVisited(String url) {
        return visitedUrls.contains(url);
    }

    public int size() {
        return visitedUrls.size();
    }

    public void clear() {
        visitedUrls.clear();
    }
}