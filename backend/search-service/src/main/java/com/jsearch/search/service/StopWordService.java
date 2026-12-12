package com.jsearch.search.service;

import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class StopWordService {

    private static final Set<String> STOP_WORDS = Set.of(
            "a",
            "an",
            "and",
            "are",
            "as",
            "at",
            "be",
            "by",
            "for",
            "from",
            "has",
            "have",
            "how",
            "i",
            "in",
            "is",
            "it",
            "of",
            "on",
            "or",
            "that",
            "the",
            "this",
            "to",
            "was",
            "were",
            "what",
            "when",
            "where",
            "which",
            "who",
            "why",
            "with"
    );

    public boolean isStopWord(String word) {
        return word != null && STOP_WORDS.contains(word);
    }
}