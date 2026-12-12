package com.jsearch.search.service;

import com.jsearch.search.entity.Document;
import com.jsearch.search.repository.DocumentRepository;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final IndexingService indexingService;
    private final HashService hashService;
    private final CacheManager cacheManager;

    public DocumentService(
            DocumentRepository documentRepository,
            IndexingService indexingService,
            HashService hashService,
            CacheManager cacheManager
    ) {
        this.documentRepository = documentRepository;
        this.indexingService = indexingService;
        this.hashService = hashService;
        this.cacheManager = cacheManager;
    }

    public Document createDocument(
            String url,
            String title,
            String content
    ) {

        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException(
                    "URL cannot be empty"
            );
        }

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException(
                    "Content cannot be empty"
            );
        }

        String normalizedUrl =
                url.trim();

        String urlHash =
                hashService.sha256(normalizedUrl);

        String checksum =
                hashService.sha256(content);

        /*
         * Prevent duplicate URL.
         */
        Optional<Document> existingByUrl =
                documentRepository.findByUrlHash(urlHash);

        if (existingByUrl.isPresent()) {
            return existingByUrl.get();
        }

        /*
         * Prevent duplicate content.
         */
        Optional<Document> existingByChecksum =
                documentRepository.findByChecksum(checksum);

        if (existingByChecksum.isPresent()) {
            return existingByChecksum.get();
        }

        Document document = new Document();

        document.setUrl(normalizedUrl);
        document.setUrlHash(urlHash);
        document.setTitle(title);
        document.setContent(content);
        document.setChecksum(checksum);
        document.setCrawledAt(LocalDateTime.now());

        /*
         * Save document first so that it receives
         * its generated database ID.
         */
        Document saved =
                documentRepository.save(document);

        /*
         * Build inverted index.
         */
        indexingService.indexDocument(saved);

        /*
         * A new document has changed the searchable
         * dataset, so previously cached search results
         * are no longer guaranteed to be complete.
         */
        Cache searchCache =
                cacheManager.getCache("searchResults");

        if (searchCache != null) {
            try {
                searchCache.clear();
            } catch (RuntimeException ignored) {
                /* Cache invalidation failure must not break indexing. */
            }
        }

        return saved;
    }

    @Transactional(readOnly = true)
    public Optional<Document> findById(Long id) {
        return documentRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Document> findAll() {
        return documentRepository.findAll();
    }

    public void deleteById(Long id) {

        documentRepository.deleteById(id);

        /*
         * Deleting a document changes the searchable
         * dataset, so cached search results must be
         * invalidated.
         */
        Cache searchCache =
                cacheManager.getCache("searchResults");

        if (searchCache != null) {
            try {
                searchCache.clear();
            } catch (RuntimeException ignored) {
                /* Cache invalidation failure must not break indexing. */
            }
        }
    }
}