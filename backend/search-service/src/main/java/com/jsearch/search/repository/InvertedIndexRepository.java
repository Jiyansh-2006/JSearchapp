package com.jsearch.search.repository;

import com.jsearch.search.entity.InvertedIndex;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvertedIndexRepository
        extends JpaRepository<InvertedIndex, Long> {

    List<InvertedIndex> findByTermId(Long termId);

    List<InvertedIndex> findByDocumentId(Long documentId);

    List<InvertedIndex> findByTermIdIn(List<Long> termIds);

    boolean existsByTermIdAndDocumentId(Long termId, Long documentId);

    Optional<InvertedIndex> findByTermIdAndDocumentId(
            Long termId,
            Long documentId
    );
}