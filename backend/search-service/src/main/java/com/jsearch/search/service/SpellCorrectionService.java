package com.jsearch.search.service;

import com.jsearch.search.entity.Term;
import com.jsearch.search.repository.TermRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SpellCorrectionService {

    private final TermRepository termRepository;

    public SpellCorrectionService(
            TermRepository termRepository
    ) {
        this.termRepository = termRepository;
    }

    public String correctWord(String word) {

        if (word == null || word.isBlank()) {
            return word;
        }

        String normalized =
                word.trim().toLowerCase();

        /*
         * Exact match always wins.
         */
        if (termRepository
                .findByTerm(normalized)
                .isPresent()) {

            return normalized;
        }

        /*
         * Only search terms with a reasonable
         * length difference.
         *
         * Example:
         *
         * "javva" (5)
         *
         * searches candidates between
         * length 2 and 8.
         */
        int minLength =
                Math.max(
                        1,
                        normalized.length() - 3
                );

        int maxLength =
                normalized.length() + 3;

        /*
         * Get only the best candidates from DB.
         *
         * We don't need every term.
         */
        List<Term> candidates =
                termRepository
                        .findCandidatesForSpellCorrection(
                                minLength,
                                maxLength,
                                PageRequest.of(
                                        0,
                                        100
                                )
                        );

        String bestMatch =
                normalized;

        int bestDistance =
                Integer.MAX_VALUE;

        long bestDocumentFrequency =
                -1L;

        for (Term term :
                candidates) {

            if (term.getTerm() == null ||
                    term.getTerm().isBlank()) {

                continue;
            }

            String candidate =
                    term.getTerm()
                            .toLowerCase();

            int distance =
                    levenshteinDistance(
                            normalized,
                            candidate
                    );

            long documentFrequency =
                    term.getDocumentFrequency();

            /*
             * Prefer smaller edit distance.
             *
             * If two candidates have the
             * same distance, prefer the one
             * appearing in more documents.
             */
            if (distance < bestDistance ||
                    (
                            distance == bestDistance &&
                                    documentFrequency >
                                            bestDocumentFrequency
                    )) {

                bestDistance =
                        distance;

                bestMatch =
                        candidate;

                bestDocumentFrequency =
                        documentFrequency;
            }
        }

        /*
         * Only correct small mistakes.
         */
        int maximumAllowedDistance =
                getMaximumAllowedDistance(
                        normalized.length()
                );

        if (bestDistance <=
                maximumAllowedDistance) {

            return bestMatch;
        }

        /*
         * No reliable correction.
         */
        return normalized;
    }

    private int getMaximumAllowedDistance(
            int length
    ) {

        if (length <= 3) {
            return 1;
        }

        if (length <= 6) {
            return 2;
        }

        return 3;
    }

    private int levenshteinDistance(
            String a,
            String b
    ) {

        /*
         * Make the shorter string the columns
         * to reduce memory usage.
         */
        if (a.length() < b.length()) {
            // Keep current orientation.
        }

        int[][] dp =
                new int[
                        a.length() + 1
                        ][
                        b.length() + 1
                        ];

        for (int i = 0;
             i <= a.length();
             i++) {

            dp[i][0] = i;
        }

        for (int j = 0;
             j <= b.length();
             j++) {

            dp[0][j] = j;
        }

        for (int i = 1;
             i <= a.length();
             i++) {

            for (int j = 1;
                 j <= b.length();
                 j++) {

                int cost =
                        a.charAt(i - 1)
                                ==
                                b.charAt(j - 1)
                                ? 0
                                : 1;

                dp[i][j] =
                        Math.min(
                                Math.min(
                                        dp[i - 1][j] + 1,
                                        dp[i][j - 1] + 1
                                ),
                                dp[i - 1][j - 1]
                                        + cost
                        );
            }
        }

        return dp[
                a.length()
                ][
                b.length()
                ];
    }
}