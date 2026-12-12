package com.jsearch.search.service;

import com.jsearch.search.entity.Document;
import com.jsearch.search.repository.DocumentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private IndexingService indexingService;

    @Mock
    private HashService hashService;

    @Mock
    private CacheManager cacheManager;

    @Mock
    private Cache searchCache;

    private DocumentService documentService;

    @BeforeEach
    void setUp() {

        MockitoAnnotations.openMocks(this);

        documentService =
                new DocumentService(
                        documentRepository,
                        indexingService,
                        hashService,
                        cacheManager
                );
    }

    @Test
    void shouldRejectNullUrl() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> documentService.createDocument(
                                null,
                                "Title",
                                "Content"
                        )
                );

        assertEquals(
                "URL cannot be empty",
                exception.getMessage()
        );

        verifyNoInteractions(
                documentRepository,
                indexingService,
                hashService,
                cacheManager
        );
    }

    @Test
    void shouldRejectBlankUrl() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> documentService.createDocument(
                                "   ",
                                "Title",
                                "Content"
                        )
                );

        assertEquals(
                "URL cannot be empty",
                exception.getMessage()
        );

        verifyNoInteractions(
                documentRepository,
                indexingService,
                hashService,
                cacheManager
        );
    }

    @Test
    void shouldRejectNullContent() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> documentService.createDocument(
                                "https://example.com",
                                "Title",
                                null
                        )
                );

        assertEquals(
                "Content cannot be empty",
                exception.getMessage()
        );

        verifyNoInteractions(
                documentRepository,
                indexingService,
                hashService,
                cacheManager
        );
    }

    @Test
    void shouldRejectBlankContent() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> documentService.createDocument(
                                "https://example.com",
                                "Title",
                                "   "
                        )
                );

        assertEquals(
                "Content cannot be empty",
                exception.getMessage()
        );

        verifyNoInteractions(
                documentRepository,
                indexingService,
                hashService,
                cacheManager
        );
    }

    @Test
    void shouldReturnExistingDocumentWhenUrlIsDuplicate() {

        String url = "https://example.com";
        String urlHash = "url-hash";

        Document existingDocument = new Document();
        existingDocument.setUrl(url);
        existingDocument.setTitle("Existing");
        existingDocument.setContent("Existing content");

        when(hashService.sha256(url))
                .thenReturn(urlHash);

        when(documentRepository.findByUrlHash(urlHash))
                .thenReturn(Optional.of(existingDocument));

        Document result =
                documentService.createDocument(
                        url,
                        "New title",
                        "New content"
                );

        assertSame(
                existingDocument,
                result
        );

        verify(documentRepository)
                .findByUrlHash(urlHash);

        verify(documentRepository, never())
                .findByChecksum(any());

        verify(documentRepository, never())
                .save(any(Document.class));

        verifyNoInteractions(indexingService);
        verifyNoInteractions(cacheManager);
    }

    @Test
    void shouldReturnExistingDocumentWhenContentIsDuplicate() {

        String url = "https://example.com";
        String urlHash = "url-hash";
        String checksum = "content-hash";

        Document existingDocument = new Document();
        existingDocument.setUrl("https://other.com");
        existingDocument.setTitle("Existing");
        existingDocument.setContent("Same content");

        when(hashService.sha256(url))
                .thenReturn(urlHash);

        when(hashService.sha256("Same content"))
                .thenReturn(checksum);

        when(documentRepository.findByUrlHash(urlHash))
                .thenReturn(Optional.empty());

        when(documentRepository.findByChecksum(checksum))
                .thenReturn(Optional.of(existingDocument));

        Document result =
                documentService.createDocument(
                        url,
                        "New title",
                        "Same content"
                );

        assertSame(
                existingDocument,
                result
        );

        verify(documentRepository)
                .findByUrlHash(urlHash);

        verify(documentRepository)
                .findByChecksum(checksum);

        verify(documentRepository, never())
                .save(any(Document.class));

        verifyNoInteractions(indexingService);
        verifyNoInteractions(cacheManager);
    }

    @Test
    void shouldCreateAndIndexNewDocument() {

        String url = "https://example.com";
        String title = "Example";
        String content = "Example content";

        String urlHash = "url-hash";
        String checksum = "content-hash";

        when(hashService.sha256(url))
                .thenReturn(urlHash);

        when(hashService.sha256(content))
                .thenReturn(checksum);

        when(documentRepository.findByUrlHash(urlHash))
                .thenReturn(Optional.empty());

        when(documentRepository.findByChecksum(checksum))
                .thenReturn(Optional.empty());

        when(documentRepository.save(any(Document.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        when(cacheManager.getCache("searchResults"))
                .thenReturn(searchCache);

        Document result =
                documentService.createDocument(
                        url,
                        title,
                        content
                );

        assertNotNull(result);

        assertEquals(
                url,
                result.getUrl()
        );

        assertEquals(
                title,
                result.getTitle()
        );

        assertEquals(
                content,
                result.getContent()
        );

        assertEquals(
                urlHash,
                result.getUrlHash()
        );

        assertEquals(
                checksum,
                result.getChecksum()
        );

        assertNotNull(
                result.getCrawledAt()
        );

        verify(documentRepository)
                .save(any(Document.class));

        verify(indexingService)
                .indexDocument(result);

        verify(searchCache)
                .clear();
    }

    @Test
    void shouldNormalizeUrlBeforeHashingAndSaving() {

        String originalUrl =
                "   https://example.com/page   ";

        String normalizedUrl =
                "https://example.com/page";

        String content =
                "Example content";

        when(hashService.sha256(normalizedUrl))
                .thenReturn("url-hash");

        when(hashService.sha256(content))
                .thenReturn("content-hash");

        when(documentRepository.findByUrlHash("url-hash"))
                .thenReturn(Optional.empty());

        when(documentRepository.findByChecksum("content-hash"))
                .thenReturn(Optional.empty());

        when(documentRepository.save(any(Document.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        when(cacheManager.getCache("searchResults"))
                .thenReturn(searchCache);

        Document result =
                documentService.createDocument(
                        originalUrl,
                        "Title",
                        content
                );

        assertEquals(
                normalizedUrl,
                result.getUrl()
        );

        verify(hashService)
                .sha256(normalizedUrl);

        verify(documentRepository)
                .findByUrlHash("url-hash");

        verify(documentRepository)
                .save(any(Document.class));
    }

    @Test
    void shouldFindDocumentById() {

        Long id = 1L;

        Document document = new Document();
        document.setUrl("https://example.com");

        when(documentRepository.findById(id))
                .thenReturn(Optional.of(document));

        Optional<Document> result =
                documentService.findById(id);

        assertTrue(result.isPresent());

        assertSame(
                document,
                result.get()
        );

        verify(documentRepository)
                .findById(id);
    }

    @Test
    void shouldReturnEmptyWhenDocumentDoesNotExist() {

        Long id = 999L;

        when(documentRepository.findById(id))
                .thenReturn(Optional.empty());

        Optional<Document> result =
                documentService.findById(id);

        assertTrue(result.isEmpty());

        verify(documentRepository)
                .findById(id);
    }

    @Test
    void shouldFindAllDocuments() {

        Document document1 = new Document();
        document1.setUrl("https://example.com");

        Document document2 = new Document();
        document2.setUrl("https://example.org");

        List<Document> documents =
                List.of(
                        document1,
                        document2
                );

        when(documentRepository.findAll())
                .thenReturn(documents);

        List<Document> result =
                documentService.findAll();

        assertEquals(
                2,
                result.size()
        );

        assertSame(
                documents,
                result
        );

        verify(documentRepository)
                .findAll();
    }

    @Test
    void shouldDeleteDocumentAndClearCache() {

        Long id = 1L;

        when(cacheManager.getCache("searchResults"))
                .thenReturn(searchCache);

        documentService.deleteById(id);

        verify(documentRepository)
                .deleteById(id);

        verify(cacheManager)
                .getCache("searchResults");

        verify(searchCache)
                .clear();
    }

    @Test
    void shouldDeleteDocumentEvenWhenCacheDoesNotExist() {

        Long id = 2L;

        when(cacheManager.getCache("searchResults"))
                .thenReturn(null);

        assertDoesNotThrow(
                () -> documentService.deleteById(id)
        );

        verify(documentRepository)
                .deleteById(id);

        verify(cacheManager)
                .getCache("searchResults");

        verify(searchCache, never())
                .clear();
    }
}