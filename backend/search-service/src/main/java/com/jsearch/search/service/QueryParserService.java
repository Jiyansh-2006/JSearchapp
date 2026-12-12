package com.jsearch.search.service;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
public class QueryParserService {

    private final StopWordService stopWordService;

    public QueryParserService(
            StopWordService stopWordService
    ) {
        this.stopWordService = stopWordService;
    }

    /**
     * Parses a search query into unique, normalized non-stopword tokens
     * preserving first-occurrence order.
     */
    public List<String> parse(String query) {
        return tokenize(query).stream()
                .distinct()
                .toList();
    }

    /**
     * Tokenizes document or phrase text into normalized non-stopword tokens
     * while preserving duplicates and positional order for TF & proximity indexing.
     */
    public List<String> tokenize(String text) {

        if (text == null || text.isBlank()) {
            return List.of();
        }

        String normalized = text
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", " ")
                .trim();

        if (normalized.isBlank()) {
            return List.of();
        }

        return Arrays.stream(normalized.split("\\s+"))
                .map(String::trim)
                .filter(token -> !token.isEmpty())
                .filter(token -> !stopWordService.isStopWord(token))
                .toList();
    }
}
