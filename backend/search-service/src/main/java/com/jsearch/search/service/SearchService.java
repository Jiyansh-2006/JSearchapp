package com.jsearch.search.service;

import com.jsearch.search.dto.SearchResponse;
import com.jsearch.search.dto.SearchResult;
import com.jsearch.search.entity.Document;
import com.jsearch.search.entity.InvertedIndex;
import com.jsearch.search.entity.QueryLog;
import com.jsearch.search.entity.SearchQuery;
import com.jsearch.search.entity.Term;
import com.jsearch.search.repository.DocumentRepository;
import com.jsearch.search.repository.InvertedIndexRepository;
import com.jsearch.search.repository.QueryLogRepository;
import com.jsearch.search.repository.SearchQueryRepository;
import com.jsearch.search.repository.TermRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional
public class SearchService {

    private final SpellCorrectionService spellCorrectionService;
    private final SearchQueryRepository searchQueryRepository;
    private final TermRepository termRepository;
    private final InvertedIndexRepository invertedIndexRepository;
    private final DocumentRepository documentRepository;
    private final QueryParserService queryParserService;
    private final RankingService rankingService;
    private final CacheManager cacheManager;
    private final QueryLogRepository queryLogRepository;
    private final AsyncQueryLogService asyncQueryLogService;
    private LiveWebSearchService liveWebSearchService;
    private AsyncAutoIndexService asyncAutoIndexService;

    @Autowired(required = false)
    public void setLiveWebSearchService(LiveWebSearchService liveWebSearchService) {
        this.liveWebSearchService = liveWebSearchService;
    }

    @Autowired(required = false)
    public void setAsyncAutoIndexService(AsyncAutoIndexService asyncAutoIndexService) {
        this.asyncAutoIndexService = asyncAutoIndexService;
    }

    /*
     * Main constructor used by Spring Boot.
     */
    @Autowired
    public SearchService(
            TermRepository termRepository,
            InvertedIndexRepository invertedIndexRepository,
            DocumentRepository documentRepository,
            QueryParserService queryParserService,
            RankingService rankingService,
            SearchQueryRepository searchQueryRepository,
            SpellCorrectionService spellCorrectionService,
            CacheManager cacheManager,
            QueryLogRepository queryLogRepository,
            AsyncQueryLogService asyncQueryLogService
    ) {
        this.termRepository = termRepository;
        this.invertedIndexRepository = invertedIndexRepository;
        this.documentRepository = documentRepository;
        this.queryParserService = queryParserService;
        this.rankingService = rankingService;
        this.searchQueryRepository = searchQueryRepository;
        this.spellCorrectionService = spellCorrectionService;
        this.cacheManager = cacheManager;
        this.queryLogRepository = queryLogRepository;
        this.asyncQueryLogService = asyncQueryLogService;
    }

    /*
     * Backward-compatible constructor for existing unit tests.
     */
    public SearchService(
            TermRepository termRepository,
            InvertedIndexRepository invertedIndexRepository,
            DocumentRepository documentRepository,
            QueryParserService queryParserService,
            RankingService rankingService,
            SearchQueryRepository searchQueryRepository,
            SpellCorrectionService spellCorrectionService,
            CacheManager cacheManager
    ) {
        this(
                termRepository,
                invertedIndexRepository,
                documentRepository,
                queryParserService,
                rankingService,
                searchQueryRepository,
                spellCorrectionService,
                cacheManager,
                null,
                null
        );
    }

    public SearchResponse search(
            String query,
            int page,
            int size
    ) {

        long start =
                System.currentTimeMillis();

        /*
         * Record aggregated search history.
         */
        if (query != null && !query.isBlank()) {
            recordSearchQuery(query);
        }

        /*
         * Protect and normalize pagination parameters.
         */
        page = Math.max(page, 0);

        size = Math.min(
                Math.max(size, 1),
                50
        );

        String normalizedQuery =
                query == null
                        ? ""
                        : query.trim().toLowerCase();

        String cacheKey =
                normalizedQuery
                        + "::"
                        + page
                        + "::"
                        + size;

        Cache searchCache =
                cacheManager.getCache(
                        "searchResults"
                );

        /*
         * CACHE LOOKUP
         */
        if (searchCache != null &&
                !normalizedQuery.isBlank()) {

            SearchResponse cachedResponse = null;
            try {
                cachedResponse =
                        searchCache.get(
                                cacheKey,
                                SearchResponse.class
                        );
            } catch (RuntimeException ignored) {
                /* Redis/cache downtime must never break search. */
            }

            if (cachedResponse != null) {

                long tookMs =
                        System.currentTimeMillis()
                                - start;

                Long queryLogId =
                        recordQueryLog(
                                query,
                                cachedResponse.getTotalResults(),
                                tookMs
                        );

                return new SearchResponse(
                        cachedResponse.getQuery(),
                        cachedResponse.getTotalResults(),
                        tookMs,
                        cachedResponse.getResults(),
                        queryLogId
                );
            }
        }

        /*
         * EMPTY QUERY
         */
        if (query == null || query.isBlank()) {

            long tookMs =
                    System.currentTimeMillis()
                            - start;

            Long queryLogId =
                    recordQueryLog(
                            query,
                            0,
                            tookMs
                    );

            return new SearchResponse(
                    query,
                    0,
                    tookMs,
                    List.of(),
                    queryLogId
            );
        }

        /*
         * QUERY PARSING
         */
        List<String> tokens =
                queryParserService.parse(query);

        /*
         * PHRASE SEARCH
         */
        String phrase =
                extractPhrase(query);

        /*
         * If parsing produced no tokens.
         */
        if (tokens.isEmpty()) {

            long tookMs =
                    System.currentTimeMillis()
                            - start;

            Long queryLogId =
                    recordQueryLog(
                            query,
                            0,
                            tookMs
                    );

            return new SearchResponse(
                    query,
                    0,
                    tookMs,
                    List.of(),
                    queryLogId
            );
        }

        /*
         * FIND TERMS (try exact tokens first; only apply spell correction
         * if exact tokens are absent from the local index so real internet
         * terms are never overwritten by unrelated local words).
         */
        List<Term> terms =
                tokens.stream()
                        .distinct()
                        .map(termRepository::findByTerm)
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .toList();

        if (terms.isEmpty()) {
            List<String> correctedTokens = new ArrayList<>();
            for (String token : tokens) {
                correctedTokens.add(spellCorrectionService.correctWord(token));
            }
            terms = correctedTokens.stream()
                    .distinct()
                    .filter(corrected -> !tokens.contains(corrected))
                    .map(termRepository::findByTerm)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .toList();
        }

        /*
         * LOCAL BM25 + PHRASE RANKING
         */
        List<SearchResult> localRankedResults = List.of();

        if (!terms.isEmpty()) {
            List<Long> termIds =
                    terms.stream()
                            .map(Term::getId)
                            .toList();

            List<InvertedIndex> indexes =
                    invertedIndexRepository
                            .findByTermIdIn(termIds);

            Map<Long, List<InvertedIndex>>
                    indexesByDocument =
                    indexes.stream()
                            .filter(index ->
                                    index.getDocument() != null &&
                                            index.getDocument().getId() != null
                            )
                            .collect(
                                    Collectors.groupingBy(
                                            index ->
                                                    index.getDocument().getId()
                                    )
                            );

            if (!indexesByDocument.isEmpty()) {
                long totalDocuments =
                        documentRepository.count();

                double averageDocumentLength =
                        calculateAverageDocumentLength();

                localRankedResults =
                        indexesByDocument.entrySet()
                                .stream()
                                .map(entry -> {

                                    List<InvertedIndex>
                                            documentIndexes =
                                            entry.getValue();

                                    Document document =
                                            documentIndexes
                                                    .get(0)
                                                    .getDocument();

                                    double score =
                                            rankingService
                                                    .calculateScore(
                                                            document,
                                                            documentIndexes,
                                                            termIds,
                                                            totalDocuments,
                                                            averageDocumentLength
                                                    );

                                    if (phrase != null &&
                                            !phrase.isBlank()) {

                                        double phraseBoost =
                                                calculatePhraseBoost(
                                                        documentIndexes,
                                                        phrase
                                                );

                                        score += phraseBoost;
                                    }

                                    String snippet =
                                            createSnippet(
                                                    document.getContent(),
                                                    tokens
                                            );

                                    String highlightedSnippet =
                                            highlightSnippet(
                                                    snippet,
                                                    tokens
                                            );

                                    SearchResult result =
                                            new SearchResult(
                                                    document.getId(),
                                                    document.getTitle(),
                                                    document.getUrl(),
                                                    snippet,
                                                    score
                                            );

                                    result.setHighlightedSnippet(
                                            highlightedSnippet
                                    );

                                    return result;
                                })
                                .sorted(
                                        Comparator
                                                .comparingDouble(
                                                        SearchResult::getScore
                                                )
                                                .reversed()
                                )
                                .toList();
            }
        }

        /*
         * HYBRID MERGE WITH LIVE INTERNET SEARCH
         */
        List<SearchResult> rankedResults = new ArrayList<>(localRankedResults);
        if (liveWebSearchService != null && rankedResults.size() < (page + 1) * size) {
            List<LiveWebSearchService.LiveWebResult> liveResults =
                    liveWebSearchService.searchWeb(query, Math.max(size * 2, 15));

            if (!liveResults.isEmpty()) {
                Set<String> seenUrls = new LinkedHashSet<>();
                for (SearchResult existing : rankedResults) {
                    if (existing.getUrl() != null) {
                        seenUrls.add(normalizeUrlKey(existing.getUrl()));
                    }
                }

                List<LiveWebSearchService.LiveWebResult> toAutoIndex = new ArrayList<>();
                double liveScore = 0.99;

                for (LiveWebSearchService.LiveWebResult live : liveResults) {
                    String key = normalizeUrlKey(live.url());
                    if (key.isEmpty() || !seenUrls.add(key)) {
                        continue;
                    }

                    String snippet = live.snippet() != null ? live.snippet() : "";
                    SearchResult result = new SearchResult(
                            null,
                            live.title(),
                            live.url(),
                            snippet,
                            liveScore
                    );
                    result.setHighlightedSnippet(highlightSnippet(snippet, tokens));
                    rankedResults.add(result);
                    toAutoIndex.add(live);
                    liveScore = Math.max(0.1, liveScore - 0.03);
                }

                if (asyncAutoIndexService != null && !toAutoIndex.isEmpty()) {
                    asyncAutoIndexService.indexLiveResults(toAutoIndex);
                }
            }
        }

        if (rankedResults.isEmpty()) {

            long tookMs =
                    System.currentTimeMillis()
                            - start;

            Long queryLogId =
                    recordQueryLog(
                            query,
                            0,
                            tookMs
                    );

            return new SearchResponse(
                    query,
                    0,
                    tookMs,
                    List.of(),
                    queryLogId
            );
        }

        /*
         * TOTAL RESULTS BEFORE PAGINATION
         */
        long totalResults =
                rankedResults.size();

        /*
         * PAGINATION
         */
        int from =
                page * size;

        if (from >= rankedResults.size()) {

            rankedResults =
                    List.of();

        } else {

            int to =
                    Math.min(
                            from + size,
                            rankedResults.size()
                    );

            rankedResults =
                    rankedResults.subList(
                            from,
                            to
                    );
        }

        /*
         * EXECUTION TIME
         */
        long tookMs =
                System.currentTimeMillis()
                        - start;

        /*
         * INDIVIDUAL QUERY LOG
         */
        Long queryLogId =
                recordQueryLog(
                        query,
                        totalResults,
                        tookMs
                );

        /*
         * RESPONSE
         */
        SearchResponse response =
                new SearchResponse(
                        query,
                        totalResults,
                        tookMs,
                        rankedResults,
                        queryLogId
                );

        /*
         * CACHE
         *
         * Do NOT cache queryLogId.
         */
        if (searchCache != null &&
                !normalizedQuery.isBlank()) {

            SearchResponse cacheResponse =
                    new SearchResponse(
                            query,
                            totalResults,
                            tookMs,
                            rankedResults
                    );

            try {
                searchCache.put(
                        cacheKey,
                        cacheResponse
                );
            } catch (RuntimeException ignored) {
                /* Redis/cache downtime must never break search. */
            }
        }

        return response;
    }

    /*
     * =========================================================
     * QUERY LOGGING
     * =========================================================
     */

    private Long recordQueryLog(
            String query,
            long resultCount,
            long latencyMs
    ) {

        /*
         * The backward-compatible constructor used by existing
         * unit tests does not provide analytics dependencies.
         */
        if (queryLogRepository == null) {
            return null;
        }

        try {

            QueryLog queryLog =
                    new QueryLog();

            queryLog.setQueryText(
                    query == null
                            ? ""
                            : query
            );

            /*
             * Create the row immediately with placeholder
             * analytics values.
             */
            queryLog.setResultCount(0);

            queryLog.setLatencyMs(0L);

            queryLog.setCreatedAt(
                    LocalDateTime.now()
            );

            /*
             * Use save(), not saveAndFlush().
             */
            QueryLog saved =
                    queryLogRepository.save(
                            queryLog
                    );

            if (saved == null ||
                    saved.getId() == null) {

                return null;
            }

            Long queryLogId =
                    saved.getId();

            /*
             * Final result count and latency are updated
             * asynchronously.
             */
            if (asyncQueryLogService != null) {

                asyncQueryLogService.finalizeQueryLog(
                        queryLogId,
                        resultCount,
                        latencyMs
                );
            }

            return queryLogId;

        } catch (Exception e) {

            /*
             * Analytics must never break the actual search.
             */
            return null;
        }
    }

    /*
     * =========================================================
     * DOCUMENT LENGTH
     * =========================================================
     */

    private double calculateAverageDocumentLength() {

        Double average =
                documentRepository
                        .calculateAverageDocumentLength();

        if (average == null ||
                average <= 0) {

            return 1.0;
        }

        return average;
    }

    /*
     * =========================================================
     * SEARCH SNIPPET
     * =========================================================
     */

    private String createSnippet(
            String content,
            List<String> tokens
    ) {

        if (content == null ||
                content.isBlank()) {

            return "";
        }

        String cleanContent =
                content
                        .replaceAll("\\s+", " ")
                        .trim();

        if (tokens == null ||
                tokens.isEmpty()) {

            return limitSnippet(
                    cleanContent
            );
        }

        String lowerContent =
                cleanContent.toLowerCase();

        int bestPosition =
                Integer.MAX_VALUE;

        for (String token : tokens) {

            int position =
                    lowerContent.indexOf(
                            token.toLowerCase()
                    );

            if (position >= 0 &&
                    position < bestPosition) {

                bestPosition =
                        position;
            }
        }

        if (bestPosition ==
                Integer.MAX_VALUE) {

            return limitSnippet(
                    cleanContent
            );
        }

        int start =
                Math.max(
                        0,
                        bestPosition - 80
                );

        int end =
                Math.min(
                        cleanContent.length(),
                        start + 200
                );

        String snippet =
                cleanContent.substring(
                        start,
                        end
                );

        if (start > 0) {
            snippet =
                    "... " + snippet;
        }

        if (end < cleanContent.length()) {
            snippet =
                    snippet + " ...";
        }

        return snippet;
    }

    private String limitSnippet(
            String content
    ) {

        int maxLength = 200;

        if (content.length() <= maxLength) {
            return content;
        }

        return content.substring(
                0,
                maxLength
        ) + "...";
    }

    /*
     * =========================================================
     * PHRASE SEARCH
     * =========================================================
     */

    private String extractPhrase(
            String query
    ) {

        if (query == null ||
                query.isBlank()) {

            return null;
        }

        int firstQuote =
                query.indexOf('"');

        int secondQuote =
                query.indexOf(
                        '"',
                        firstQuote + 1
                );

        if (firstQuote < 0 ||
                secondQuote <= firstQuote) {

            return null;
        }

        String phrase =
                query.substring(
                        firstQuote + 1,
                        secondQuote
                ).trim();

        return phrase.isBlank()
                ? null
                : phrase;
    }

    private double calculatePhraseBoost(
            List<InvertedIndex> indexes,
            String phrase
    ) {

        List<String> phraseTokens =
                queryParserService.tokenize(
                        phrase
                );

        if (phraseTokens.isEmpty()) {
            return 0.0;
        }

        Map<String, InvertedIndex>
                indexByTerm =
                new HashMap<>();

        for (InvertedIndex index :
                indexes) {

            if (index.getTerm() == null ||
                    index.getTerm().getTerm() == null) {

                continue;
            }

            indexByTerm.put(
                    index.getTerm().getTerm(),
                    index
            );
        }

        /*
         * Get positions for every phrase term.
         *
         * Positions are already deserialized by Hibernate
         * from PostgreSQL JSONB into List<Integer>.
         */
        List<List<Integer>> positions =
                new ArrayList<>();

        for (String token :
                phraseTokens) {

            InvertedIndex index =
                    indexByTerm.get(token);

            if (index == null ||
                    index.getPositions() == null ||
                    index.getPositions().isEmpty()) {

                return 0.0;
            }

            positions.add(
                    index.getPositions()
            );
        }

        /*
         * Check for consecutive term positions.
         */
        for (Integer startPosition :
                positions.get(0)) {

            if (startPosition == null) {
                continue;
            }

            boolean phraseMatches =
                    true;

            for (int i = 1;
                 i < positions.size();
                 i++) {

                int expectedPosition =
                        startPosition + i;

                if (!positions
                        .get(i)
                        .contains(
                                expectedPosition
                        )) {

                    phraseMatches = false;
                    break;
                }
            }

            if (phraseMatches) {

                /*
                 * Exact phrase boost.
                 */
                return 2.0;
            }
        }

        return 0.0;
    }

    /*
     * =========================================================
     * SEARCH QUERY HISTORY
     * =========================================================
     */

    private void recordSearchQuery(
            String query
    ) {

        String normalizedQuery =
                query.trim()
                        .toLowerCase();

        SearchQuery searchQuery =
                searchQueryRepository
                        .findByQuery(
                                normalizedQuery
                        )
                        .orElseGet(() -> {

                            SearchQuery newQuery =
                                    new SearchQuery();

                            newQuery.setQuery(
                                    normalizedQuery
                            );

                            newQuery.setSearchCount(
                                    0L
                            );

                            newQuery.setLastSearchedAt(
                                    LocalDateTime.now()
                            );

                            return newQuery;
                        });

        searchQuery.setSearchCount(
                searchQuery.getSearchCount() + 1
        );

        searchQuery.setLastSearchedAt(
                LocalDateTime.now()
        );

        searchQueryRepository.save(
                searchQuery
        );
    }

    /*
     * =========================================================
     * HIGHLIGHT SEARCH TERMS
     * =========================================================
     */

    private String highlightSnippet(
            String snippet,
            List<String> tokens
    ) {

        if (snippet == null ||
                snippet.isBlank() ||
                tokens == null ||
                tokens.isEmpty()) {

            return snippet;
        }

        String highlighted =
                escapeHtml(snippet);

        /*
         * Highlight each search term.
         */
        for (String token : tokens) {

            if (token == null ||
                    token.isBlank()) {

                continue;
            }

            String escapedToken =
                    Pattern.quote(
                            escapeHtml(token)
                    );

            highlighted =
                    highlighted.replaceAll(
                            "(?i)(" +
                                    escapedToken +
                                    ")",
                            "<b>$1</b>"
                    );
        }

        return highlighted;
    }

    /*
     * =========================================================
     * HTML ESCAPING
     * =========================================================
     */

    private String escapeHtml(
            String text
    ) {

        if (text == null) {
            return "";
        }

        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String normalizeUrlKey(String url) {
        if (url == null) {
            return "";
        }
        String trimmed = url.trim().toLowerCase(Locale.ROOT);
        while (trimmed.endsWith("/") && trimmed.length() > 8) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }
}