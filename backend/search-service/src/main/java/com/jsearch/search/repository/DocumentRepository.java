package com.jsearch.search.repository;

import com.jsearch.search.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    Optional<Document> findByUrlHash(String urlHash);

    Optional<Document> findByChecksum(String checksum);

    boolean existsByUrlHash(String urlHash);

    boolean existsByChecksum(String checksum);

    @Query("""
        SELECT AVG(
            CASE
                WHEN d.content IS NULL OR d.content = ''
                THEN 0
                ELSE
                    LENGTH(d.content)
                    -
                    LENGTH(
                        REPLACE(
                            TRIM(d.content),
                            ' ',
                            ''
                        )
                    )
                    + 1
            END
        )
        FROM Document d
        """)
    Double calculateAverageDocumentLength();
}