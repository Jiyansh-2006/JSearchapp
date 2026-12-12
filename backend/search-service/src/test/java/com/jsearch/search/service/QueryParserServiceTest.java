package com.jsearch.search.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class QueryParserServiceTest {

    @Mock
    private StopWordService stopWordService;

    private QueryParserService queryParserService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        queryParserService =
                new QueryParserService(stopWordService);
    }

    @Test
    void shouldReturnEmptyListForNullQuery() {

        List<String> result =
                queryParserService.parse(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verifyNoInteractions(stopWordService);
    }

    @Test
    void shouldReturnEmptyListForBlankQuery() {

        List<String> result =
                queryParserService.parse("   ");

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verifyNoInteractions(stopWordService);
    }

    @Test
    void shouldConvertTokensToLowercase() {

        when(stopWordService.isStopWord(anyString()))
                .thenReturn(false);

        List<String> result =
                queryParserService.parse(
                        "Java SPRING Boot"
                );

        assertEquals(
                List.of("java", "spring", "boot"),
                result
        );
    }

    @Test
    void shouldRemovePunctuation() {

        when(stopWordService.isStopWord(anyString()))
                .thenReturn(false);

        List<String> result =
                queryParserService.parse(
                        "Hello, world! Java."
                );

        assertEquals(
                List.of("hello", "world", "java"),
                result
        );
    }

    @Test
    void shouldHandleMultipleSpaces() {

        when(stopWordService.isStopWord(anyString()))
                .thenReturn(false);

        List<String> result =
                queryParserService.parse(
                        "java     spring      boot"
                );

        assertEquals(
                List.of("java", "spring", "boot"),
                result
        );
    }

    @Test
    void shouldRemoveStopWords() {

        when(stopWordService.isStopWord("the"))
                .thenReturn(true);

        when(stopWordService.isStopWord("java"))
                .thenReturn(false);

        when(stopWordService.isStopWord("language"))
                .thenReturn(false);

        List<String> result =
                queryParserService.parse(
                        "the java language"
                );

        assertEquals(
                List.of("java", "language"),
                result
        );

        verify(stopWordService)
                .isStopWord("the");

        verify(stopWordService)
                .isStopWord("java");

        verify(stopWordService)
                .isStopWord("language");
    }

    @Test
    void shouldRemoveDuplicateTokens() {

        when(stopWordService.isStopWord(anyString()))
                .thenReturn(false);

        List<String> result =
                queryParserService.parse(
                        "Java java JAVA spring spring"
                );

        assertEquals(
                List.of("java", "spring"),
                result
        );
    }

    @Test
    void shouldReturnEmptyForOnlyPunctuation() {

        List<String> result =
                queryParserService.parse(
                        "!@#$%^&*()"
                );

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verifyNoInteractions(stopWordService);
    }

    @Test
    void shouldRemoveUnsupportedCharacters() {

        when(stopWordService.isStopWord(anyString()))
                .thenReturn(false);

        List<String> result =
                queryParserService.parse(
                        "java@spring#boot"
                );

        assertEquals(
                List.of("java", "spring", "boot"),
                result
        );
    }

    @Test
    void shouldKeepNumbers() {

        when(stopWordService.isStopWord(anyString()))
                .thenReturn(false);

        List<String> result =
                queryParserService.parse(
                        "java 17 spring 2026"
                );

        assertEquals(
                List.of(
                        "java",
                        "17",
                        "spring",
                        "2026"
                ),
                result
        );
    }

    @Test
    void shouldHandleMixedCaseAndPunctuationTogether() {

        when(stopWordService.isStopWord(anyString()))
                .thenReturn(false);

        List<String> result =
                queryParserService.parse(
                        "Java, SPRING-BOOT! 2026."
                );

        assertEquals(
                List.of(
                        "java",
                        "spring",
                        "boot",
                        "2026"
                ),
                result
        );
    }

    @Test
    void shouldPreserveFirstOccurrenceOrder() {

        when(stopWordService.isStopWord(anyString()))
                .thenReturn(false);

        List<String> result =
                queryParserService.parse(
                        "java spring java boot spring"
                );

        assertEquals(
                List.of(
                        "java",
                        "spring",
                        "boot"
                ),
                result
        );
    }
}