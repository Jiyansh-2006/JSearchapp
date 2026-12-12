package com.jsearch.search.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StopWordServiceTest {

    private StopWordService stopWordService;

    @BeforeEach
    void setUp() {
        stopWordService = new StopWordService();
    }

    @Test
    void shouldRecognizeCommonStopWords() {

        assertTrue(stopWordService.isStopWord("the"));
        assertTrue(stopWordService.isStopWord("and"));
        assertTrue(stopWordService.isStopWord("is"));
        assertTrue(stopWordService.isStopWord("of"));
        assertTrue(stopWordService.isStopWord("to"));
    }

    @Test
    void shouldRecognizeAllStopWords() {

        String[] stopWords = {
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
        };

        for (String word : stopWords) {
            assertTrue(
                    stopWordService.isStopWord(word),
                    "Expected '" + word + "' to be a stop word"
            );
        }
    }

    @Test
    void shouldReturnFalseForNormalWords() {

        assertFalse(stopWordService.isStopWord("java"));
        assertFalse(stopWordService.isStopWord("spring"));
        assertFalse(stopWordService.isStopWord("database"));
        assertFalse(stopWordService.isStopWord("search"));
        assertFalse(stopWordService.isStopWord("engine"));
    }

    @Test
    void shouldBeCaseSensitive() {

        assertTrue(stopWordService.isStopWord("the"));

        assertFalse(stopWordService.isStopWord("The"));
        assertFalse(stopWordService.isStopWord("THE"));
        assertFalse(stopWordService.isStopWord("ThE"));
    }

    @Test
    void shouldReturnFalseForNull() {

        assertFalse(stopWordService.isStopWord(null));
    }

    @Test
    void shouldReturnFalseForEmptyString() {

        assertFalse(stopWordService.isStopWord(""));
    }

    @Test
    void shouldReturnFalseForWhitespace() {

        assertFalse(stopWordService.isStopWord(" "));
        assertFalse(stopWordService.isStopWord("   "));
        assertFalse(stopWordService.isStopWord("\t"));
    }

    @Test
    void shouldReturnFalseForWordWithLeadingOrTrailingSpaces() {

        assertFalse(stopWordService.isStopWord(" the"));
        assertFalse(stopWordService.isStopWord("the "));
        assertFalse(stopWordService.isStopWord(" the "));
    }

    @Test
    void shouldRecognizeSingleLetterStopWord() {

        assertTrue(stopWordService.isStopWord("a"));
        assertTrue(stopWordService.isStopWord("i"));
    }

    @Test
    void shouldRecognizeQuestionWords() {

        assertTrue(stopWordService.isStopWord("how"));
        assertTrue(stopWordService.isStopWord("what"));
        assertTrue(stopWordService.isStopWord("when"));
        assertTrue(stopWordService.isStopWord("where"));
        assertTrue(stopWordService.isStopWord("which"));
        assertTrue(stopWordService.isStopWord("who"));
        assertTrue(stopWordService.isStopWord("why"));
    }

    @Test
    void shouldRecognizePrepositionsAndConjunctions() {

        assertTrue(stopWordService.isStopWord("at"));
        assertTrue(stopWordService.isStopWord("by"));
        assertTrue(stopWordService.isStopWord("for"));
        assertTrue(stopWordService.isStopWord("from"));
        assertTrue(stopWordService.isStopWord("in"));
        assertTrue(stopWordService.isStopWord("on"));
        assertTrue(stopWordService.isStopWord("with"));
        assertTrue(stopWordService.isStopWord("and"));
        assertTrue(stopWordService.isStopWord("or"));
    }
}