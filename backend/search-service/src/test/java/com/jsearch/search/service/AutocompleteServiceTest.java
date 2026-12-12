package com.jsearch.search.service;

import com.jsearch.search.entity.SearchQuery;
import com.jsearch.search.entity.Term;
import com.jsearch.search.repository.SearchQueryRepository;
import com.jsearch.search.repository.TermRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AutocompleteServiceTest {

    @Mock
    private TermRepository termRepository;

    @Mock
    private SearchQueryRepository searchQueryRepository;

    private AutocompleteService autocompleteService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        autocompleteService =
                new AutocompleteService(
                        termRepository,
                        searchQueryRepository
                );
    }

    @Test
    void shouldReturnEmptyListForNullQuery() {

        List<String> result =
                autocompleteService.suggest(
                        null,
                        5
                );

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verifyNoInteractions(
                termRepository,
                searchQueryRepository
        );
    }

    @Test
    void shouldReturnEmptyListForBlankQuery() {

        List<String> result =
                autocompleteService.suggest(
                        "   ",
                        5
                );

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verifyNoInteractions(
                termRepository,
                searchQueryRepository
        );
    }

    @Test
    void shouldTrimAndNormalizeQuery() {

        when(
                searchQueryRepository
                        .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of());

        when(
                termRepository
                        .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of());

        autocompleteService.suggest(
                "  JAVA  ",
                5
        );

        verify(searchQueryRepository)
                .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                        eq("java"),
                        eq(PageRequest.of(0, 5))
                );

        verify(termRepository)
                .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                        eq("java"),
                        eq(PageRequest.of(0, 5))
                );
    }

    @Test
    void shouldReturnPopularSearchQueriesFirst() {

        SearchQuery query1 =
                createSearchQuery("java tutorial");

        SearchQuery query2 =
                createSearchQuery("java spring");

        Term term =
                createTerm("javascript");

        when(
                searchQueryRepository
                        .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(
                List.of(query1, query2)
        );

        when(
                termRepository
                        .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(
                List.of(term)
        );

        List<String> result =
                autocompleteService.suggest(
                        "java",
                        5
                );

        assertEquals(
                List.of(
                        "java tutorial",
                        "java spring",
                        "javascript"
                ),
                result
        );
    }

    @Test
    void shouldAddTermsAfterSearchQueries() {

        SearchQuery query =
                createSearchQuery("java tutorial");

        Term term1 =
                createTerm("java");

        Term term2 =
                createTerm("javascript");

        when(
                searchQueryRepository
                        .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of(query));

        when(
                termRepository
                        .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(
                List.of(term1, term2)
        );

        List<String> result =
                autocompleteService.suggest(
                        "java",
                        5
                );

        assertEquals(
                List.of(
                        "java tutorial",
                        "java",
                        "javascript"
                ),
                result
        );
    }

    @Test
    void shouldRemoveDuplicateSuggestions() {

        SearchQuery query =
                createSearchQuery("java");

        Term term1 =
                createTerm("java");

        Term term2 =
                createTerm("javascript");

        when(
                searchQueryRepository
                        .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of(query));

        when(
                termRepository
                        .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(
                List.of(term1, term2)
        );

        List<String> result =
                autocompleteService.suggest(
                        "java",
                        5
                );

        assertEquals(
                List.of(
                        "java",
                        "javascript"
                ),
                result
        );

        assertEquals(
                2,
                result.size()
        );
    }

    @Test
    void shouldRespectRequestedLimit() {

        SearchQuery query1 =
                createSearchQuery("java tutorial");

        SearchQuery query2 =
                createSearchQuery("java spring");

        SearchQuery query3 =
                createSearchQuery("java boot");

        Term term =
                createTerm("javascript");

        when(
                searchQueryRepository
                        .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(
                List.of(
                        query1,
                        query2,
                        query3
                )
        );

        when(
                termRepository
                        .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of(term));

        List<String> result =
                autocompleteService.suggest(
                        "java",
                        2
                );

        assertEquals(
                List.of(
                        "java tutorial",
                        "java spring"
                ),
                result
        );

        assertEquals(2, result.size());
    }

    @Test
    void shouldNormalizeLimitBelowOneToOne() {

        when(
                searchQueryRepository
                        .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of());

        when(
                termRepository
                        .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of());

        autocompleteService.suggest(
                "java",
                0
        );

        verify(searchQueryRepository)
                .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                        eq("java"),
                        eq(PageRequest.of(0, 1))
                );

        verify(termRepository)
                .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                        eq("java"),
                        eq(PageRequest.of(0, 1))
                );
    }

    @Test
    void shouldNormalizeNegativeLimitToOne() {

        when(
                searchQueryRepository
                        .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of());

        when(
                termRepository
                        .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of());

        autocompleteService.suggest(
                "java",
                -5
        );

        verify(searchQueryRepository)
                .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                        eq("java"),
                        eq(PageRequest.of(0, 1))
                );
    }

    @Test
    void shouldCapLimitAtTen() {

        when(
                searchQueryRepository
                        .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of());

        when(
                termRepository
                        .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of());

        autocompleteService.suggest(
                "java",
                100
        );

        verify(searchQueryRepository)
                .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                        eq("java"),
                        eq(PageRequest.of(0, 10))
                );

        verify(termRepository)
                .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                        eq("java"),
                        eq(PageRequest.of(0, 10))
                );
    }

    @Test
    void shouldReturnOnlySearchQueriesWhenTheyFillLimit() {

        SearchQuery query1 =
                createSearchQuery("java");

        SearchQuery query2 =
                createSearchQuery("java spring");

        when(
                searchQueryRepository
                        .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(
                List.of(query1, query2)
        );

        when(
                termRepository
                        .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(
                List.of(
                        createTerm("java"),
                        createTerm("javascript")
                )
        );

        List<String> result =
                autocompleteService.suggest(
                        "java",
                        2
                );

        assertEquals(
                List.of(
                        "java",
                        "java spring"
                ),
                result
        );
    }

    @Test
    void shouldReturnOnlyTermsWhenNoSearchQueriesExist() {

        Term term1 =
                createTerm("java");

        Term term2 =
                createTerm("javascript");

        when(
                searchQueryRepository
                        .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of());

        when(
                termRepository
                        .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(
                List.of(term1, term2)
        );

        List<String> result =
                autocompleteService.suggest(
                        "java",
                        5
                );

        assertEquals(
                List.of(
                        "java",
                        "javascript"
                ),
                result
        );
    }

    @Test
    void shouldReturnEmptyWhenBothRepositoriesReturnEmpty() {

        when(
                searchQueryRepository
                        .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of());

        when(
                termRepository
                        .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of());

        List<String> result =
                autocompleteService.suggest(
                        "java",
                        5
                );

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRequestSameLimitFromBothRepositories() {

        when(
                searchQueryRepository
                        .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of());

        when(
                termRepository
                        .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of());

        autocompleteService.suggest(
                "java",
                7
        );

        verify(searchQueryRepository)
                .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                        eq("java"),
                        eq(PageRequest.of(0, 7))
                );

        verify(termRepository)
                .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                        eq("java"),
                        eq(PageRequest.of(0, 7))
                );
    }

    @Test
    void shouldPreserveSuggestionOrder() {

        SearchQuery query1 =
                createSearchQuery("java basics");

        SearchQuery query2 =
                createSearchQuery("java advanced");

        Term term1 =
                createTerm("java");

        Term term2 =
                createTerm("javascript");

        when(
                searchQueryRepository
                        .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(
                List.of(query1, query2)
        );

        when(
                termRepository
                        .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(
                List.of(term1, term2)
        );

        List<String> result =
                autocompleteService.suggest(
                        "java",
                        10
                );

        assertEquals(
                List.of(
                        "java basics",
                        "java advanced",
                        "java",
                        "javascript"
                ),
                result
        );
    }

    @Test
    void shouldHandleDuplicateSearchQueries() {

        SearchQuery query1 =
                createSearchQuery("java");

        SearchQuery query2 =
                createSearchQuery("java");

        when(
                searchQueryRepository
                        .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(
                List.of(query1, query2)
        );

        when(
                termRepository
                        .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                                eq("java"),
                                any(PageRequest.class)
                        )
        ).thenReturn(List.of());

        List<String> result =
                autocompleteService.suggest(
                        "java",
                        10
                );

        assertEquals(
                List.of("java"),
                result
        );
    }

    private SearchQuery createSearchQuery(
            String query
    ) {
        SearchQuery searchQuery =
                new SearchQuery();

        searchQuery.setQuery(query);

        return searchQuery;
    }

    private Term createTerm(
            String term
    ) {
        Term result =
                new Term();

        result.setTerm(term);

        return result;
    }
}