package com.jsearch.search.repository;

import com.jsearch.search.entity.SearchQuery;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SearchQueryRepository
        extends JpaRepository<SearchQuery, Long> {

    Optional<SearchQuery> findByQuery(
            String query
    );

    List<SearchQuery>
    findByQueryStartingWithIgnoreCaseOrderBySearchCountDesc(
            String prefix,
            Pageable pageable
    );
}