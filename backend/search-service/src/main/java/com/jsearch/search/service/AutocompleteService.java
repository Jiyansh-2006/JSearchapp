package com.jsearch.search.service;

import com.jsearch.search.entity.SearchQuery;
import com.jsearch.search.entity.Term;
import com.jsearch.search.repository.SearchQueryRepository;
import com.jsearch.search.repository.TermRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AutocompleteService {

    private final TermRepository termRepository;
    private final SearchQueryRepository searchQueryRepository;

    public AutocompleteService(
            TermRepository termRepository,
            SearchQueryRepository searchQueryRepository
    ) {
        this.termRepository = termRepository;
        this.searchQueryRepository = searchQueryRepository;
    }

    public List<String> suggest(
            String query,
            int limit
    ) {

        if (query == null || query.isBlank()) {
            return List.of();
        }

        String prefix =
                query.trim().toLowerCase();

        limit = Math.min(
                Math.max(limit, 1),
                10
        );

        /*
         * Get popular search queries.
         */
        List<SearchQuery> querySuggestions =
                searchQueryRepository
                        .findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
                                prefix,
                                PageRequest.of(
                                        0,
                                        limit
                                )
                        );

        /*
         * Get individual indexed terms.
         */
        List<Term> termSuggestions =
                termRepository
                        .findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
                                prefix,
                                PageRequest.of(
                                        0,
                                        limit
                                )
                        );

        /*
         * Combine both sources.
         */
        List<String> suggestions =
                new ArrayList<>();

        /*
         * Add popular search queries first.
         */
        for (SearchQuery searchQuery :
                querySuggestions) {

            if (!suggestions.contains(
                    searchQuery.getQuery()
            )) {

                suggestions.add(
                        searchQuery.getQuery()
                );
            }

            if (suggestions.size() >= limit) {
                break;
            }
        }

        /*
         * Add individual terms.
         */
        if (suggestions.size() < limit) {

            for (Term term :
                    termSuggestions) {

                if (!suggestions.contains(
                        term.getTerm()
                )) {

                    suggestions.add(
                            term.getTerm()
                    );
                }

                if (suggestions.size() >= limit) {
                    break;
                }
            }
        }

        return suggestions;
    }
}