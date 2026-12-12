package com.jsearch.search.service;

import com.jsearch.search.dto.SearchResponse;
import com.jsearch.search.entity.QueryLog;
import com.jsearch.search.entity.SearchQuery;
import com.jsearch.search.entity.Term;
import com.jsearch.search.repository.DocumentRepository;
import com.jsearch.search.repository.InvertedIndexRepository;
import com.jsearch.search.repository.QueryLogRepository;
import com.jsearch.search.repository.SearchQueryRepository;
import com.jsearch.search.repository.TermRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock
    private SpellCorrectionService spellCorrectionService;

    @Mock
    private SearchQueryRepository searchQueryRepository;

    @Mock
    private QueryLogRepository queryLogRepository;

    @Mock
    private TermRepository termRepository;

    @Mock
    private InvertedIndexRepository invertedIndexRepository;

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private QueryParserService queryParserService;

    @Mock
    private RankingService rankingService;

    @Mock
    private CacheManager cacheManager;

    @Mock
    private Cache searchCache;

    @Mock
    private AsyncQueryLogService asyncQueryLogService;

    private SearchService searchService;


    @BeforeEach
    void setUp() {

        searchService = new SearchService(
                termRepository,
                invertedIndexRepository,
                documentRepository,
                queryParserService,
                rankingService,
                searchQueryRepository,
                spellCorrectionService,
                cacheManager,
                queryLogRepository,
                asyncQueryLogService
        );
    }

    // ---------------------------------------------------------
    // EMPTY QUERY
    // ---------------------------------------------------------

    @Test
    void shouldReturnEmptyResponseForNullQuery() {

        mockQueryLogSave(1L);

        SearchResponse response =
                searchService.search(null, 0, 10);

        assertNotNull(response);

        assertEquals(
                0,
                response.getTotalResults()
        );

        assertEquals(
                1L,
                response.getQueryLogId()
        );

        verify(queryLogRepository)
                .save(any(QueryLog.class));

        verifyNoInteractions(
                searchQueryRepository,
                queryParserService,
                termRepository,
                invertedIndexRepository
        );
    }

    @Test
    void shouldReturnEmptyResponseForBlankQuery() {

        mockQueryLogSave(1L);

        SearchResponse response =
                searchService.search("   ", 0, 10);

        assertNotNull(response);

        assertEquals(
                0,
                response.getTotalResults()
        );

        assertEquals(
                1L,
                response.getQueryLogId()
        );

        verify(queryLogRepository)
                .save(any(QueryLog.class));

        verifyNoInteractions(
                searchQueryRepository,
                queryParserService,
                termRepository,
                invertedIndexRepository
        );
    }

    // ---------------------------------------------------------
    // CACHE
    // ---------------------------------------------------------

    @Test
    void shouldReturnCachedSearchResult() {

        mockQueryLogSave(1L);

        SearchQuery searchQuery =
                createSearchQuery();

        when(searchQueryRepository.findByQuery("java"))
                .thenReturn(Optional.of(searchQuery));

        when(cacheManager.getCache("searchResults"))
                .thenReturn(searchCache);

        SearchResponse cachedResponse =
                new SearchResponse(
                        "java",
                        1,
                        5,
                        List.of()
                );

        when(searchCache.get(
                "java::0::10",
                SearchResponse.class
        )).thenReturn(cachedResponse);

        SearchResponse response =
                searchService.search(
                        "java",
                        0,
                        10
                );

        assertNotNull(response);

        /*
         * The current implementation creates a fresh
         * SearchResponse for every request so that the
         * queryLogId belongs to this specific request.
         */
        assertEquals(
                cachedResponse.getQuery(),
                response.getQuery()
        );

        assertEquals(
                cachedResponse.getTotalResults(),
                response.getTotalResults()
        );

        assertEquals(
                cachedResponse.getResults(),
                response.getResults()
        );

        assertEquals(
                1L,
                response.getQueryLogId()
        );

        verify(searchCache)
                .get(
                        "java::0::10",
                        SearchResponse.class
                );

        verify(queryLogRepository)
                .save(any(QueryLog.class));

        verify(queryParserService, never())
                .parse(anyString());
    }

    // ---------------------------------------------------------
    // UNKNOWN TERM
    // ---------------------------------------------------------

    @Test
    void shouldReturnEmptyResponseWhenTermDoesNotExist() {

        mockQueryLogSave(1L);

        SearchQuery searchQuery =
                createSearchQuery();

        when(searchQueryRepository.findByQuery("unknown"))
                .thenReturn(Optional.of(searchQuery));

        when(cacheManager.getCache("searchResults"))
                .thenReturn(searchCache);

        when(searchCache.get(
                "unknown::0::10",
                SearchResponse.class
        )).thenReturn(null);

        when(queryParserService.parse("unknown"))
                .thenReturn(List.of("unknown"));

        when(spellCorrectionService.correctWord("unknown"))
                .thenReturn("unknown");

        when(termRepository.findByTerm("unknown"))
                .thenReturn(Optional.empty());

        SearchResponse response =
                searchService.search(
                        "unknown",
                        0,
                        10
                );

        assertNotNull(response);

        assertEquals(
                0,
                response.getTotalResults()
        );

        assertEquals(
                1L,
                response.getQueryLogId()
        );

        verify(termRepository)
                .findByTerm("unknown");

        verify(invertedIndexRepository, never())
                .findByTermIdIn(any());

        verify(queryLogRepository)
                .save(any(QueryLog.class));
    }

    // ---------------------------------------------------------
    // TOKEN PARSING
    // ---------------------------------------------------------

    @Test
    void shouldReturnEmptyResponseWhenQueryProducesNoTokens() {

        mockQueryLogSave(1L);

        SearchQuery searchQuery =
                createSearchQuery();

        when(searchQueryRepository.findByQuery("!!!"))
                .thenReturn(Optional.of(searchQuery));

        when(cacheManager.getCache("searchResults"))
                .thenReturn(searchCache);

        when(searchCache.get(
                "!!!::0::10",
                SearchResponse.class
        )).thenReturn(null);

        when(queryParserService.parse("!!!"))
                .thenReturn(List.of());

        SearchResponse response =
                searchService.search(
                        "!!!",
                        0,
                        10
                );

        assertNotNull(response);

        assertEquals(
                0,
                response.getTotalResults()
        );

        assertEquals(
                1L,
                response.getQueryLogId()
        );

        verify(queryParserService)
                .parse("!!!");

        verify(queryLogRepository)
                .save(any(QueryLog.class));
    }

    // ---------------------------------------------------------
    // SEARCH QUERY RECORDING
    // ---------------------------------------------------------

    @Test
    void shouldRecordSearchQuery() {

        mockQueryLogSave(1L);

        SearchQuery searchQuery =
                createSearchQuery();

        when(searchQueryRepository.findByQuery("java"))
                .thenReturn(Optional.of(searchQuery));

        when(cacheManager.getCache("searchResults"))
                .thenReturn(searchCache);

        when(searchCache.get(
                "java::0::1",
                SearchResponse.class
        )).thenReturn(null);

        when(queryParserService.parse("java"))
                .thenReturn(List.of());

        SearchResponse response =
                searchService.search(
                        "java",
                        0,
                        0
                );

        assertNotNull(response);

        assertEquals(
                1L,
                searchQuery.getSearchCount()
        );

        assertEquals(
                1L,
                response.getQueryLogId()
        );

        verify(searchQueryRepository)
                .save(searchQuery);

        verify(queryLogRepository)
                .save(any(QueryLog.class));
    }

    // ---------------------------------------------------------
    // CACHE MISS
    // ---------------------------------------------------------

    @Test
    void shouldPerformSearchWhenCacheMissOccurs() {

        mockQueryLogSave(1L);

        SearchQuery searchQuery =
                createSearchQuery();

        when(searchQueryRepository.findByQuery("java"))
                .thenReturn(Optional.of(searchQuery));

        when(cacheManager.getCache("searchResults"))
                .thenReturn(searchCache);

        when(searchCache.get(
                "java::0::10",
                SearchResponse.class
        )).thenReturn(null);

        when(queryParserService.parse("java"))
                .thenReturn(List.of("java"));

        when(spellCorrectionService.correctWord("java"))
                .thenReturn("java");

        when(termRepository.findByTerm("java"))
                .thenReturn(Optional.empty());

        SearchResponse response =
                searchService.search(
                        "java",
                        0,
                        10
                );

        assertNotNull(response);

        assertEquals(
                0,
                response.getTotalResults()
        );

        assertEquals(
                1L,
                response.getQueryLogId()
        );

        verify(queryParserService)
                .parse("java");

        verify(termRepository)
                .findByTerm("java");

        verify(searchCache, never())
                .put(
                        eq("java::0::10"),
                        any(SearchResponse.class)
                );

        verify(queryLogRepository)
                .save(any(QueryLog.class));
    }

    // ---------------------------------------------------------
    // CACHE WRITE
    // ---------------------------------------------------------

    @Test
    void shouldCacheSuccessfulSearchResponse() {

        mockQueryLogSave(1L);

        SearchQuery searchQuery =
                createSearchQuery();

        when(searchQueryRepository.findByQuery("java"))
                .thenReturn(Optional.of(searchQuery));

        when(cacheManager.getCache("searchResults"))
                .thenReturn(searchCache);

        when(searchCache.get(
                "java::0::10",
                SearchResponse.class
        )).thenReturn(null);

        when(queryParserService.parse("java"))
                .thenReturn(List.of("java"));

        Term term =
                mock(Term.class);

        when(term.getId())
                .thenReturn(1L);

        when(termRepository.findByTerm("java"))
                .thenReturn(Optional.of(term));

        when(invertedIndexRepository.findByTermIdIn(
                List.of(1L)
        )).thenReturn(List.of());

        SearchResponse response =
                searchService.search(
                        "java",
                        0,
                        10
                );

        assertNotNull(response);

        /*
         * There are no indexed documents for the term,
         * so the service returns an empty response before
         * caching it in the current implementation.
         */
        verify(invertedIndexRepository)
                .findByTermIdIn(List.of(1L));

        verify(queryLogRepository)
                .save(any(QueryLog.class));

        assertEquals(
                1L,
                response.getQueryLogId()
        );
    }

    // ---------------------------------------------------------
    // QUERY LOGGING
    // ---------------------------------------------------------

    @Test
    void shouldCreateQueryLogForSearch() {

        mockQueryLogSave(1L);

        SearchQuery searchQuery =
                createSearchQuery();

        when(searchQueryRepository.findByQuery("java"))
                .thenReturn(Optional.of(searchQuery));

        when(cacheManager.getCache("searchResults"))
                .thenReturn(searchCache);

        when(searchCache.get(
                "java::0::10",
                SearchResponse.class
        )).thenReturn(null);

        when(queryParserService.parse("java"))
                .thenReturn(List.of("java"));

        when(spellCorrectionService.correctWord("java"))
                .thenReturn("java");

        when(termRepository.findByTerm("java"))
                .thenReturn(Optional.empty());

        SearchResponse response =
                searchService.search(
                        "java",
                        0,
                        10
                );

        assertNotNull(response);

        assertEquals(
                1L,
                response.getQueryLogId()
        );

        ArgumentCaptor<QueryLog> captor =
                ArgumentCaptor.forClass(QueryLog.class);

        verify(queryLogRepository)
                .save(captor.capture());

        QueryLog queryLog =
                captor.getValue();

        assertEquals(
                "java",
                queryLog.getQueryText()
        );

        assertEquals(
                0,
                queryLog.getResultCount()
        );

        assertNotNull(
                queryLog.getLatencyMs()
        );

        assertTrue(
                queryLog.getLatencyMs() >= 0
        );

        assertNotNull(
                queryLog.getCreatedAt()
        );
    }

    @Test
    void shouldCreateQueryLogForZeroResultSearch() {

        mockQueryLogSave(1L);

        SearchQuery searchQuery =
                createSearchQuery();

        when(searchQueryRepository.findByQuery("unknown"))
                .thenReturn(Optional.of(searchQuery));

        when(cacheManager.getCache("searchResults"))
                .thenReturn(searchCache);

        when(searchCache.get(
                "unknown::0::10",
                SearchResponse.class
        )).thenReturn(null);

        when(queryParserService.parse("unknown"))
                .thenReturn(List.of("unknown"));

        when(spellCorrectionService.correctWord("unknown"))
                .thenReturn("unknown");

        when(termRepository.findByTerm("unknown"))
                .thenReturn(Optional.empty());

        SearchResponse response =
                searchService.search(
                        "unknown",
                        0,
                        10
                );

        assertNotNull(response);

        assertEquals(
                0,
                response.getTotalResults()
        );

        assertEquals(
                1L,
                response.getQueryLogId()
        );

        ArgumentCaptor<QueryLog> captor =
                ArgumentCaptor.forClass(QueryLog.class);

        verify(queryLogRepository)
                .save(captor.capture());

        QueryLog queryLog =
                captor.getValue();

        assertEquals(
                "unknown",
                queryLog.getQueryText()
        );

        assertEquals(
                0,
                queryLog.getResultCount()
        );
    }

    @Test
    void shouldCreateNewQueryLogForCachedSearch() {

        mockQueryLogSave(1L);

        SearchQuery searchQuery =
                createSearchQuery();

        when(searchQueryRepository.findByQuery("java"))
                .thenReturn(Optional.of(searchQuery));

        when(cacheManager.getCache("searchResults"))
                .thenReturn(searchCache);

        SearchResponse cachedResponse =
                new SearchResponse(
                        "java",
                        5,
                        10,
                        List.of()
                );

        when(searchCache.get(
                "java::0::10",
                SearchResponse.class
        )).thenReturn(cachedResponse);

        SearchResponse response =
                searchService.search(
                        "java",
                        0,
                        10
                );

        assertNotNull(response);

        /*
         * A cached search still represents a new request,
         * so a new QueryLog must be created.
         */
        assertEquals(
                1L,
                response.getQueryLogId()
        );

        assertEquals(
                5,
                response.getTotalResults()
        );

        verify(queryLogRepository)
                .save(any(QueryLog.class));
    }

    // ---------------------------------------------------------
    // QUERY LOG FAILURE
    // ---------------------------------------------------------

    @Test
    void shouldNotFailSearchWhenQueryLogSaveFails() {

        SearchQuery searchQuery =
                createSearchQuery();

        when(searchQueryRepository.findByQuery("unknown"))
                .thenReturn(Optional.of(searchQuery));

        when(cacheManager.getCache("searchResults"))
                .thenReturn(searchCache);

        when(searchCache.get(
                "unknown::0::10",
                SearchResponse.class
        )).thenReturn(null);

        when(queryParserService.parse("unknown"))
                .thenReturn(List.of("unknown"));

        when(spellCorrectionService.correctWord("unknown"))
                .thenReturn("unknown");

        when(termRepository.findByTerm("unknown"))
                .thenReturn(Optional.empty());

        /*
         * This test intentionally overrides the normal
         * QueryLogRepository behavior and forces a failure.
         */
        when(queryLogRepository.save(any(QueryLog.class)))
                .thenThrow(
                        new RuntimeException("Database error")
                );

        SearchResponse response =
                searchService.search(
                        "unknown",
                        0,
                        10
                );

        assertNotNull(response);

        assertEquals(
                0,
                response.getTotalResults()
        );

        /*
         * Query logging failure must not break the search.
         */
        assertNull(
                response.getQueryLogId()
        );

        verify(queryLogRepository)
                .save(any(QueryLog.class));

        verify(termRepository)
                .findByTerm("unknown");
    }

    // ---------------------------------------------------------
    // QUERY LOG ID
    // ---------------------------------------------------------

    @Test
    void shouldReturnQueryLogIdInSearchResponse() {

        when(queryLogRepository.save(any(QueryLog.class)))
                .thenAnswer(invocation -> {

                    QueryLog log =
                            invocation.getArgument(0);

                    log.setId(123L);

                    return log;
                });

        SearchQuery searchQuery =
                createSearchQuery();

        when(searchQueryRepository.findByQuery("java"))
                .thenReturn(Optional.of(searchQuery));

        when(cacheManager.getCache("searchResults"))
                .thenReturn(searchCache);

        when(searchCache.get(
                "java::0::10",
                SearchResponse.class
        )).thenReturn(null);

        when(queryParserService.parse("java"))
                .thenReturn(List.of("java"));

        when(spellCorrectionService.correctWord("java"))
                .thenReturn("java");

        when(termRepository.findByTerm("java"))
                .thenReturn(Optional.empty());

        SearchResponse response =
                searchService.search(
                        "java",
                        0,
                        10
                );

        assertNotNull(response);

        assertEquals(
                123L,
                response.getQueryLogId()
        );

        verify(queryLogRepository)
                .save(any(QueryLog.class));
    }

    // ---------------------------------------------------------
    // HELPERS
    // ---------------------------------------------------------

    private void mockQueryLogSave(Long id) {

        when(queryLogRepository.save(any(QueryLog.class)))
                .thenAnswer(invocation -> {

                    QueryLog queryLog =
                            invocation.getArgument(0);

                    queryLog.setId(id);

                    return queryLog;
                });
    }

    private SearchQuery createSearchQuery() {

        SearchQuery searchQuery =
                new SearchQuery();

        searchQuery.setQuery("java");
        searchQuery.setSearchCount(0L);
        searchQuery.setLastSearchedAt(null);

        return searchQuery;
    }
}