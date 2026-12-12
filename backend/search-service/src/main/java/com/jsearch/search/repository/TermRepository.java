package com.jsearch.search.repository;

import com.jsearch.search.entity.Term;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TermRepository extends JpaRepository<Term, Long> {

    Optional<Term> findByTerm(String term);

    boolean existsByTerm(String term);

    List<Term> findByTermStartingWithIgnoreCaseOrderByDocumentFrequencyDesc(
            String prefix,
            Pageable pageable
    );

    /*
     * Used by spell correction.
     *
     * Instead of loading every term from the database,
     * only load terms whose length is reasonably close
     * to the misspelled word.
     */
    @Query("""
            SELECT t
            FROM Term t
            WHERE LENGTH(t.term)
                  BETWEEN :minLength AND :maxLength
            ORDER BY t.documentFrequency DESC
            """)
    List<Term> findCandidatesForSpellCorrection(
            int minLength,
            int maxLength,
            Pageable pageable
    );
}