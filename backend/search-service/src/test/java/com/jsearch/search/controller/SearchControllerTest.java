package com.jsearch.search.controller;

import com.jsearch.search.dto.SearchResponse;
import com.jsearch.search.service.SearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SearchControllerTest {

    @Mock
    private SearchService searchService;

    private SearchController searchController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        searchController = new SearchController(searchService);
    }

    @Test
    void shouldReturnSearchResults() {

        SearchResponse response =
                new SearchResponse(
                        "java",
                        1,
                        10L,
                        Collections.emptyList()
                );

        when(searchService.search("java", 0, 10))
                .thenReturn(response);

        ResponseEntity<SearchResponse> result =
                searchController.search("java", 0, 10);

        assertEquals(200, result.getStatusCode().value());
        assertSame(response, result.getBody());

        verify(searchService)
                .search("java", 0, 10);
    }

    @Test
    void shouldUseCustomPagination() {

        SearchResponse response =
                new SearchResponse(
                        "java",
                        1,
                        5L,
                        Collections.emptyList()
                );

        when(searchService.search("java", 2, 5))
                .thenReturn(response);

        ResponseEntity<SearchResponse> result =
                searchController.search("java", 2, 5);

        assertEquals(200, result.getStatusCode().value());
        assertSame(response, result.getBody());

        verify(searchService)
                .search("java", 2, 5);
    }

    @Test
    void shouldPassQueryCorrectly() {

        SearchResponse response =
                new SearchResponse(
                        "spring boot",
                        0,
                        3L,
                        Collections.emptyList()
                );

        when(searchService.search("spring boot", 0, 10))
                .thenReturn(response);

        ResponseEntity<SearchResponse> result =
                searchController.search("spring boot", 0, 10);

        assertEquals(200, result.getStatusCode().value());
        assertSame(response, result.getBody());

        verify(searchService)
                .search("spring boot", 0, 10);
    }

    @Test
    void shouldReturnEmptyResultsWhenServiceReturnsEmptyResponse() {

        SearchResponse response =
                new SearchResponse(
                        "unknown",
                        0,
                        2L,
                        Collections.emptyList()
                );

        when(searchService.search("unknown", 0, 10))
                .thenReturn(response);

        ResponseEntity<SearchResponse> result =
                searchController.search("unknown", 0, 10);

        assertEquals(200, result.getStatusCode().value());
        assertSame(response, result.getBody());

        verify(searchService)
                .search("unknown", 0, 10);
    }

    @Test
    void shouldPropagateServiceException() {

        when(searchService.search("error", 0, 10))
                .thenThrow(new RuntimeException("Search failed"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> searchController.search("error", 0, 10)
        );

        assertEquals("Search failed", exception.getMessage());

        verify(searchService)
                .search("error", 0, 10);
    }
}