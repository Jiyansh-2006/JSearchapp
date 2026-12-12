package com.jsearch.search.service;

import com.jsearch.search.entity.Document;
import com.jsearch.search.entity.InvertedIndex;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RankingService {

    private static final double K1 = 1.2;
    private static final double B = 0.75;

    /*
     * Maximum boost given to documents
     * whose query terms occur very close together.
     */
    private static final double MAX_PROXIMITY_BOOST = 1.5;

    /**
     * Calculates the complete ranking score.
     *
     * Final score =
     *
     * BM25 score
     * +
     * proximity score
     */
    public double calculateScore(
            Document document,
            List<InvertedIndex> indexes,
            List<Long> queryTermIds,
            long totalDocuments,
            double averageDocumentLength
    ) {

        if (document == null ||
                indexes == null ||
                indexes.isEmpty() ||
                queryTermIds == null ||
                queryTermIds.isEmpty() ||
                totalDocuments <= 0) {

            return 0.0;
        }

        int documentLength =
                getDocumentLength(document);

        if (averageDocumentLength <= 0) {
            averageDocumentLength = 1.0;
        }

        Map<Long, InvertedIndex> indexMap =
                new HashMap<>();

        for (InvertedIndex index : indexes) {

            if (index.getTerm() != null &&
                    index.getTerm().getId() != null) {

                indexMap.put(
                        index.getTerm().getId(),
                        index
                );
            }
        }

        /*
         * =========================================
         * BM25 SCORE
         * =========================================
         */

        double bm25Score = 0.0;

        for (Long termId : queryTermIds) {

            InvertedIndex index =
                    indexMap.get(termId);

            if (index == null) {
                continue;
            }

            double tf =
                    index.getTermFrequency();

            double documentFrequency =
                    index.getTerm()
                            .getDocumentFrequency();

            double idf =
                    Math.log(
                            1.0 +
                                    (totalDocuments
                                            - documentFrequency
                                            + 0.5)
                                            /
                                            (documentFrequency
                                                    + 0.5)
                    );

            double lengthNormalization =
                    1.0 - B +
                            B *
                                    documentLength
                                    /
                                    averageDocumentLength;

            double termScore =
                    idf *
                            (
                                    (tf * (K1 + 1.0))
                                            /
                                            (
                                                    tf +
                                                            K1 *
                                                                    lengthNormalization
                                            )
                            );

            bm25Score += termScore;
        }

        /*
         * =========================================
         * PROXIMITY SCORE
         * =========================================
         */

        double proximityScore =
                calculateProximityScore(
                        indexes,
                        queryTermIds
                );

        return bm25Score + proximityScore;
    }

    /**
     * Calculates a proximity boost based on
     * the distance between query terms.
     *
     * Example:
     *
     * java spring boot
     *
     * positions:
     *
     * java -> 10
     * spring -> 11
     * boot -> 12
     *
     * Very close => high boost.
     *
     * Very far => low/no boost.
     */
    private double calculateProximityScore(
            List<InvertedIndex> indexes,
            List<Long> queryTermIds
    ) {

        /*
         * A single term has no proximity
         * relationship with another term.
         */
        if (queryTermIds.size() < 2) {
            return 0.0;
        }

        Map<Long, List<Integer>> positionsByTerm =
                new HashMap<>();

        for (InvertedIndex index : indexes) {

            if (index.getTerm() == null ||
                    index.getTerm().getId() == null ||
                    index.getPositions() == null ||
                    index.getPositions().isEmpty()) {

                continue;
            }

            positionsByTerm.put(
                    index.getTerm().getId(),
                    index.getPositions()
            );
        }

        /*
         * If we don't have positions for all
         * query terms, proximity cannot be calculated.
         */
        for (Long termId : queryTermIds) {

            if (!positionsByTerm.containsKey(termId) ||
                    positionsByTerm
                            .get(termId)
                            .isEmpty()) {

                return 0.0;
            }
        }

        /*
         * Find the smallest window containing
         * all query terms.
         */
        int smallestWindow =
                Integer.MAX_VALUE;

        List<Integer> firstTermPositions =
                positionsByTerm.get(
                        queryTermIds.get(0)
                );

        for (Integer startPosition :
                firstTermPositions) {

            int minimum =
                    startPosition;

            int maximum =
                    startPosition;

            boolean allTermsFound =
                    true;

            /*
             * Find the closest occurrence of
             * every other query term.
             */
            for (int i = 1;
                 i < queryTermIds.size();
                 i++) {

                List<Integer> positions =
                        positionsByTerm.get(
                                queryTermIds.get(i)
                        );

                int closest =
                        findClosestPosition(
                                positions,
                                startPosition
                        );

                if (closest == -1) {

                    allTermsFound = false;
                    break;
                }

                minimum =
                        Math.min(
                                minimum,
                                closest
                        );

                maximum =
                        Math.max(
                                maximum,
                                closest
                        );
            }

            if (allTermsFound) {

                int windowSize =
                        maximum - minimum;

                smallestWindow =
                        Math.min(
                                smallestWindow,
                                windowSize
                        );
            }
        }

        if (smallestWindow ==
                Integer.MAX_VALUE) {

            return 0.0;
        }

        /*
         * Convert distance into a boost.
         *
         * Smaller window = higher score.
         */
        return calculateBoost(
                smallestWindow,
                queryTermIds.size()
        );
    }

    /**
     * Finds the position closest to the
     * target position.
     */
    private int findClosestPosition(
            List<Integer> positions,
            int target
    ) {

        if (positions == null ||
                positions.isEmpty()) {

            return -1;
        }

        int closest = -1;

        int smallestDistance =
                Integer.MAX_VALUE;

        for (Integer position : positions) {

            if (position == null) {
                continue;
            }

            int distance =
                    Math.abs(
                            position - target
                    );

            if (distance <
                    smallestDistance) {

                smallestDistance =
                        distance;

                closest =
                        position;
            }
        }

        return closest;
    }

    /**
     * Converts proximity distance into
     * a ranking boost.
     */
    private double calculateBoost(
            int windowSize,
            int numberOfTerms
    ) {

        /*
         * Exact adjacency:
         *
         * java spring boot
         *
         * 3 terms occupy positions
         * 10,11,12.
         *
         * Window = 2.
         */
        int minimumWindow =
                Math.max(
                        numberOfTerms - 1,
                        1
                );

        /*
         * Very large distance should not
         * receive a meaningful boost.
         */
        int maximumWindow =
                20;

        if (windowSize >
                maximumWindow) {

            return 0.0;
        }

        /*
         * Normalize distance.
         */
        double closeness =
                (maximumWindow - windowSize)
                        /
                        (double)
                                (
                                        maximumWindow
                                                - minimumWindow
                                );

        closeness =
                Math.max(
                        0.0,
                        Math.min(
                                1.0,
                                closeness
                        )
                );

        /*
         * Give a stronger boost to
         * documents with very close terms.
         */
        return MAX_PROXIMITY_BOOST
                * closeness;
    }

    /**
     * Calculates document length.
     */
    private int getDocumentLength(
            Document document
    ) {

        if (document.getContent() == null ||
                document.getContent().isBlank()) {

            return 0;
        }

        return document.getContent()
                .trim()
                .split("\\s+")
                .length;
    }
}