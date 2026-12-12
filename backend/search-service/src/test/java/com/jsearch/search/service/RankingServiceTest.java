package com.jsearch.search.service;

import com.jsearch.search.entity.Document;
import com.jsearch.search.entity.InvertedIndex;
import com.jsearch.search.entity.Term;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RankingServiceTest {

    private RankingService rankingService;

    @BeforeEach
    void setUp() {
        rankingService = new RankingService();
    }

    @Test
    void shouldReturnZeroForNullDocument() {

        InvertedIndex index =
                createIndex(1L, 2L, 1, List.of(0));

        double score =
                rankingService.calculateScore(
                        null,
                        List.of(index),
                        List.of(1L),
                        10,
                        10.0
                );

        assertEquals(0.0, score);
    }

    @Test
    void shouldReturnZeroForNullIndexes() {

        Document document =
                createDocument("java spring boot");

        double score =
                rankingService.calculateScore(
                        document,
                        null,
                        List.of(1L),
                        10,
                        10.0
                );

        assertEquals(0.0, score);
    }

    @Test
    void shouldReturnZeroForEmptyIndexes() {

        Document document =
                createDocument("java spring boot");

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(),
                        List.of(1L),
                        10,
                        10.0
                );

        assertEquals(0.0, score);
    }

    @Test
    void shouldReturnZeroForNullQueryTermIds() {

        Document document =
                createDocument("java spring boot");

        InvertedIndex index =
                createIndex(
                        1L,
                        2L,
                        1,
                        List.of(0)
                );

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(index),
                        null,
                        10,
                        10.0
                );

        assertEquals(0.0, score);
    }

    @Test
    void shouldReturnZeroForEmptyQueryTermIds() {

        Document document =
                createDocument("java spring boot");

        InvertedIndex index =
                createIndex(
                        1L,
                        2L,
                        1,
                        List.of(0)
                );

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(index),
                        List.of(),
                        10,
                        10.0
                );

        assertEquals(0.0, score);
    }

    @Test
    void shouldReturnZeroWhenTotalDocumentsIsZero() {

        Document document =
                createDocument("java spring boot");

        InvertedIndex index =
                createIndex(
                        1L,
                        2L,
                        1,
                        List.of(0)
                );

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(index),
                        List.of(1L),
                        0,
                        10.0
                );

        assertEquals(0.0, score);
    }

    @Test
    void shouldCalculatePositiveBm25Score() {

        Document document =
                createDocument("java spring boot");

        InvertedIndex index =
                createIndex(
                        1L,
                        2L,
                        1,
                        List.of(0)
                );

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(index),
                        List.of(1L),
                        10,
                        3.0
                );

        assertTrue(score > 0.0);
    }

    @Test
    void shouldIncreaseScoreForHigherTermFrequency() {

        Document document =
                createDocument("java java java spring");

        InvertedIndex lowFrequencyIndex =
                createIndex(
                        1L,
                        2L,
                        1,
                        List.of(0)
                );

        InvertedIndex highFrequencyIndex =
                createIndex(
                        1L,
                        2L,
                        3,
                        List.of(0, 1, 2)
                );

        double lowFrequencyScore =
                rankingService.calculateScore(
                        document,
                        List.of(lowFrequencyIndex),
                        List.of(1L),
                        10,
                        4.0
                );

        double highFrequencyScore =
                rankingService.calculateScore(
                        document,
                        List.of(highFrequencyIndex),
                        List.of(1L),
                        10,
                        4.0
                );

        assertTrue(
                highFrequencyScore > lowFrequencyScore
        );
    }

    @Test
    void shouldReturnZeroWhenQueryTermDoesNotExist() {

        Document document =
                createDocument("java spring boot");

        InvertedIndex index =
                createIndex(
                        1L,
                        2L,
                        1,
                        List.of(0)
                );

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(index),
                        List.of(999L),
                        10,
                        3.0
                );

        assertEquals(0.0, score);
    }

    @Test
    void shouldHandleZeroAverageDocumentLength() {

        Document document =
                createDocument("java spring boot");

        InvertedIndex index =
                createIndex(
                        1L,
                        2L,
                        1,
                        List.of(0)
                );

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(index),
                        List.of(1L),
                        10,
                        0.0
                );

        assertTrue(Double.isFinite(score));
        assertTrue(score >= 0.0);
    }

    @Test
    void shouldAddProximityBoostForAdjacentTerms() {

        Document document =
                createDocument("java spring boot");

        InvertedIndex javaIndex =
                createIndex(
                        1L,
                        10L,
                        1,
                        List.of(0)
                );

        InvertedIndex springIndex =
                createIndex(
                        2L,
                        10L,
                        1,
                        List.of(1)
                );

        InvertedIndex bootIndex =
                createIndex(
                        3L,
                        10L,
                        1,
                        List.of(2)
                );

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(
                                javaIndex,
                                springIndex,
                                bootIndex
                        ),
                        List.of(1L, 2L, 3L),
                        10,
                        3.0
                );

        assertTrue(score > 1.0);
    }

    @Test
    void shouldHaveNoProximityBoostForSingleTerm() {

        Document document =
                createDocument("java spring boot");

        InvertedIndex indexWithPosition =
                createIndex(
                        1L,
                        10L,
                        1,
                        List.of(0)
                );

        double scoreWithPosition =
                rankingService.calculateScore(
                        document,
                        List.of(indexWithPosition),
                        List.of(1L),
                        10,
                        3.0
                );

        InvertedIndex indexWithoutPosition =
                createIndex(
                        1L,
                        10L,
                        1,
                        List.of()
                );

        double scoreWithoutPosition =
                rankingService.calculateScore(
                        document,
                        List.of(indexWithoutPosition),
                        List.of(1L),
                        10,
                        3.0
                );

        assertEquals(
                scoreWithPosition,
                scoreWithoutPosition,
                0.000001
        );
    }

    @Test
    void shouldReturnNoProximityBoostWhenQueryTermPositionsAreMissing() {

        Document document =
                createDocument("java spring boot");

        InvertedIndex javaIndex =
                createIndex(
                        1L,
                        10L,
                        1,
                        List.of(0)
                );

        InvertedIndex springIndex =
                createIndex(
                        2L,
                        10L,
                        1,
                        null
                );

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(
                                javaIndex,
                                springIndex
                        ),
                        List.of(1L, 2L),
                        10,
                        3.0
                );

        double expectedBm25 =
                calculateExpectedBm25(
                        1,
                        10,
                        2,
                        3,
                        3.0
                )
                        +
                        calculateExpectedBm25(
                                1,
                                10,
                                2,
                                3,
                                3.0
                        );

        assertEquals(
                expectedBm25,
                score,
                0.000001
        );
    }

    @Test
    void shouldGiveHigherScoreToCloserTerms() {

        Document document =
                createDocument("java spring boot");

        InvertedIndex javaIndex =
                createIndex(
                        1L,
                        10L,
                        1,
                        List.of(0)
                );

        InvertedIndex closeSpringIndex =
                createIndex(
                        2L,
                        10L,
                        1,
                        List.of(1)
                );

        InvertedIndex farSpringIndex =
                createIndex(
                        2L,
                        10L,
                        1,
                        List.of(10)
                );

        double closeScore =
                rankingService.calculateScore(
                        document,
                        List.of(
                                javaIndex,
                                closeSpringIndex
                        ),
                        List.of(1L, 2L),
                        10,
                        3.0
                );

        double farScore =
                rankingService.calculateScore(
                        document,
                        List.of(
                                javaIndex,
                                farSpringIndex
                        ),
                        List.of(1L, 2L),
                        10,
                        3.0
                );

        assertTrue(
                closeScore > farScore
        );
    }

    @Test
    void shouldReturnNoProximityBoostWhenTermsAreTooFarApart() {

        Document document =
                createDocument("java spring boot");

        InvertedIndex javaIndex =
                createIndex(
                        1L,
                        10L,
                        1,
                        List.of(0)
                );

        InvertedIndex springIndex =
                createIndex(
                        2L,
                        10L,
                        1,
                        List.of(25)
                );

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(
                                javaIndex,
                                springIndex
                        ),
                        List.of(1L, 2L),
                        10,
                        3.0
                );

        double expectedBm25 =
                calculateExpectedBm25(
                        1,
                        10,
                        2,
                        3,
                        3.0
                )
                        +
                        calculateExpectedBm25(
                                1,
                                10,
                                2,
                                3,
                                3.0
                        );

        assertEquals(
                expectedBm25,
                score,
                0.000001
        );
    }

    @Test
    void shouldIgnoreIndexWithNullTerm() {

        Document document =
                createDocument("java spring boot");

        InvertedIndex validIndex =
                createIndex(
                        1L,
                        10L,
                        1,
                        List.of(0)
                );

        InvertedIndex invalidIndex =
                new InvertedIndex();

        invalidIndex.setTerm(null);

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(
                                validIndex,
                                invalidIndex
                        ),
                        List.of(1L),
                        10,
                        3.0
                );

        assertTrue(score > 0.0);
    }

    @Test
    void shouldIgnoreIndexWithNullTermId() {

        Document document =
                createDocument("java spring boot");

        Term term = new Term();

        term.setId(null);
        term.setDocumentFrequency(1L);

        InvertedIndex invalidIndex =
                new InvertedIndex();

        invalidIndex.setTerm(term);
        invalidIndex.setTermFrequency(1);
        invalidIndex.setPositions(List.of(0));

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(invalidIndex),
                        List.of(999L),
                        10,
                        3.0
                );

        assertEquals(0.0, score);
    }

    @Test
    void shouldHandlePositionsAfterTypeConversion() {

        Document document =
                createDocument("java spring");

        InvertedIndex javaIndex =
                createIndex(
                        1L,
                        10L,
                        1,
                        List.of(1)
                );

        InvertedIndex springIndex =
                createIndex(
                        2L,
                        10L,
                        1,
                        List.of(2)
                );

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(
                                javaIndex,
                                springIndex
                        ),
                        List.of(1L, 2L),
                        10,
                        2.0
                );

        assertTrue(Double.isFinite(score));
        assertTrue(score > 0.0);
    }

    @Test
    void shouldHandleEmptyPositions() {

        Document document =
                createDocument("java spring");

        InvertedIndex javaIndex =
                createIndex(
                        1L,
                        10L,
                        1,
                        List.of()
                );

        InvertedIndex springIndex =
                createIndex(
                        2L,
                        10L,
                        1,
                        List.of(1)
                );

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(
                                javaIndex,
                                springIndex
                        ),
                        List.of(1L, 2L),
                        10,
                        2.0
                );

        double expectedBm25 =
                calculateExpectedBm25(
                        1,
                        10,
                        2,
                        2,
                        2.0
                )
                        +
                        calculateExpectedBm25(
                                1,
                                10,
                                2,
                                2,
                                2.0
                        );

        assertEquals(
                expectedBm25,
                score,
                0.000001
        );
    }

    @Test
    void shouldCalculateDocumentLengthFromContent() {

        Document shortDocument =
                createDocument("java");

        Document longDocument =
                createDocument(
                        "java spring boot database"
                );

        InvertedIndex index =
                createIndex(
                        1L,
                        2L,
                        1,
                        List.of(0)
                );

        double shortScore =
                rankingService.calculateScore(
                        shortDocument,
                        List.of(index),
                        List.of(1L),
                        10,
                        4.0
                );

        double longScore =
                rankingService.calculateScore(
                        longDocument,
                        List.of(index),
                        List.of(1L),
                        10,
                        4.0
                );

        assertTrue(
                Double.isFinite(shortScore)
        );

        assertTrue(
                Double.isFinite(longScore)
        );
    }

    @Test
    void shouldHandleNullDocumentContent() {

        Document document =
                new Document();

        document.setContent(null);

        InvertedIndex index =
                createIndex(
                        1L,
                        2L,
                        1,
                        List.of(0)
                );

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(index),
                        List.of(1L),
                        10,
                        1.0
                );

        assertTrue(Double.isFinite(score));
        assertTrue(score >= 0.0);
    }

    @Test
    void shouldHandleBlankDocumentContent() {

        Document document =
                new Document();

        document.setContent("   ");

        InvertedIndex index =
                createIndex(
                        1L,
                        2L,
                        1,
                        List.of(0)
                );

        double score =
                rankingService.calculateScore(
                        document,
                        List.of(index),
                        List.of(1L),
                        10,
                        1.0
                );

        assertTrue(Double.isFinite(score));
        assertTrue(score >= 0.0);
    }

    private Document createDocument(String content) {

        Document document = new Document();

        document.setContent(content);

        return document;
    }

    private InvertedIndex createIndex(
            Long termId,
            Long documentId,
            int termFrequency,
            List<Integer> positions
    ) {

        Term term = new Term();

        term.setId(termId);
        term.setDocumentFrequency(2L);

        Document document = new Document();

        document.setId(documentId);

        InvertedIndex index =
                new InvertedIndex();

        index.setTerm(term);
        index.setDocument(document);
        index.setTermFrequency(termFrequency);
        index.setPositions(positions);

        return index;
    }

    private double calculateExpectedBm25(
            int termFrequency,
            long totalDocuments,
            long documentFrequency,
            int documentLength,
            double averageDocumentLength
    ) {

        double k1 = 1.2;
        double b = 0.75;

        double idf =
                Math.log(
                        1.0 +
                                (
                                        totalDocuments
                                                - documentFrequency
                                                + 0.5
                                )
                                        /
                                        (
                                                documentFrequency
                                                        + 0.5
                                        )
                );

        double lengthNormalization =
                1.0
                        - b
                        + b
                        * documentLength
                        / averageDocumentLength;

        return idf
                * (
                (
                        termFrequency
                                * (k1 + 1.0)
                )
                        /
                        (
                                termFrequency
                                        + k1
                                        * lengthNormalization
                        )
        );
    }
}