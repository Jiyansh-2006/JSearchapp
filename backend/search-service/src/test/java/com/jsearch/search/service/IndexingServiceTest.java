package com.jsearch.search.service;

import com.jsearch.search.entity.Document;
import com.jsearch.search.entity.InvertedIndex;
import com.jsearch.search.entity.Term;
import com.jsearch.search.repository.DocumentRepository;
import com.jsearch.search.repository.InvertedIndexRepository;
import com.jsearch.search.repository.TermRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class IndexingServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private TermRepository termRepository;

    @Mock
    private InvertedIndexRepository invertedIndexRepository;

    @Mock
    private QueryParserService queryParserService;

    private IndexingService indexingService;

    @BeforeEach
    void setUp() {

        MockitoAnnotations.openMocks(this);

        indexingService =
                new IndexingService(
                        termRepository,
                        invertedIndexRepository,
                        queryParserService,
                        documentRepository
                );
    }

    @Test
    void shouldIgnoreNullDocument() {

        indexingService.indexDocument(null);

        verifyNoInteractions(
                queryParserService,
                termRepository,
                invertedIndexRepository
        );
    }

    @Test
    void shouldIgnoreDocumentWithNullContent() {

        Document document = new Document();
        document.setId(1L);
        document.setContent(null);

        indexingService.indexDocument(document);

        verifyNoInteractions(
                queryParserService,
                termRepository,
                invertedIndexRepository
        );
    }

    @Test
    void shouldParseDocumentContent() {

        Document document = new Document();
        document.setId(1L);
        document.setContent("java spring");

        when(queryParserService.tokenize("java spring"))
                .thenReturn(List.of("java", "spring"));

        when(termRepository.findByTerm(any()))
                .thenReturn(Optional.empty());

        when(termRepository.save(any(Term.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        when(invertedIndexRepository.findByTermIdAndDocumentId(
                any(),
                eq(1L)
        )).thenReturn(Optional.empty());

        indexingService.indexDocument(document);

        verify(queryParserService)
                .tokenize("java spring");
    }

    @Test
    void shouldCreateNewTerms() {

        Document document = new Document();
        document.setId(1L);
        document.setContent("java spring");

        when(queryParserService.tokenize("java spring"))
                .thenReturn(List.of("java", "spring"));

        when(termRepository.findByTerm(any()))
                .thenReturn(Optional.empty());

        when(termRepository.save(any(Term.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        when(invertedIndexRepository.findByTermIdAndDocumentId(
                any(),
                eq(1L)
        )).thenReturn(Optional.empty());

        indexingService.indexDocument(document);

        verify(termRepository, atLeast(2))
                .save(any(Term.class));

        ArgumentCaptor<Term> termCaptor =
                ArgumentCaptor.forClass(Term.class);

        verify(termRepository, atLeast(2))
                .save(termCaptor.capture());

        List<Term> savedTerms =
                termCaptor.getAllValues();

        assertTrue(
                savedTerms.stream()
                        .anyMatch(term ->
                                "java".equals(term.getTerm())
                        )
        );

        assertTrue(
                savedTerms.stream()
                        .anyMatch(term ->
                                "spring".equals(term.getTerm())
                        )
        );
    }

    @Test
    void shouldCalculateTermFrequency() {

        Document document = new Document();
        document.setId(1L);
        document.setContent("java java spring");

        when(queryParserService.tokenize("java java spring"))
                .thenReturn(
                        List.of(
                                "java",
                                "java",
                                "spring"
                        )
                );

        when(termRepository.findByTerm("java"))
                .thenReturn(Optional.empty());

        when(termRepository.findByTerm("spring"))
                .thenReturn(Optional.empty());

        when(termRepository.save(any(Term.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        when(invertedIndexRepository.findByTermIdAndDocumentId(
                any(),
                eq(1L)
        )).thenReturn(Optional.empty());

        indexingService.indexDocument(document);

        ArgumentCaptor<InvertedIndex> indexCaptor =
                ArgumentCaptor.forClass(InvertedIndex.class);

        verify(invertedIndexRepository, times(2))
                .save(indexCaptor.capture());

        List<InvertedIndex> indexes =
                indexCaptor.getAllValues();

        InvertedIndex javaIndex =
                indexes.stream()
                        .filter(index ->
                                "java".equals(
                                        index.getTerm().getTerm()
                                )
                        )
                        .findFirst()
                        .orElseThrow();

        InvertedIndex springIndex =
                indexes.stream()
                        .filter(index ->
                                "spring".equals(
                                        index.getTerm().getTerm()
                                )
                        )
                        .findFirst()
                        .orElseThrow();

        assertEquals(
                2,
                javaIndex.getTermFrequency()
        );

        assertEquals(
                1,
                springIndex.getTermFrequency()
        );
    }

    @Test
    void shouldStoreTermPositions() {

        Document document = new Document();
        document.setId(1L);
        document.setContent("java spring java");

        when(queryParserService.tokenize("java spring java"))
                .thenReturn(
                        List.of(
                                "java",
                                "spring",
                                "java"
                        )
                );

        when(termRepository.findByTerm("java"))
                .thenReturn(Optional.empty());

        when(termRepository.findByTerm("spring"))
                .thenReturn(Optional.empty());

        when(termRepository.save(any(Term.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        when(invertedIndexRepository.findByTermIdAndDocumentId(
                any(),
                eq(1L)
        )).thenReturn(Optional.empty());

        indexingService.indexDocument(document);

        ArgumentCaptor<InvertedIndex> indexCaptor =
                ArgumentCaptor.forClass(InvertedIndex.class);

        verify(invertedIndexRepository, times(2))
                .save(indexCaptor.capture());

        InvertedIndex javaIndex =
                indexCaptor.getAllValues()
                        .stream()
                        .filter(index ->
                                "java".equals(
                                        index.getTerm().getTerm()
                                )
                        )
                        .findFirst()
                        .orElseThrow();

        // FIXED: positions are now List<Integer>
        assertEquals(
                List.of(0, 2),
                javaIndex.getPositions()
        );
    }

    @Test
    void shouldCreateInvertedIndexEntry() {

        Document document = new Document();
        document.setId(10L);
        document.setContent("java");

        Term term = new Term();
        term.setId(5L);
        term.setTerm("java");
        term.setDocumentFrequency(0L);

        when(queryParserService.tokenize("java"))
                .thenReturn(List.of("java"));

        when(termRepository.findByTerm("java"))
                .thenReturn(Optional.of(term));

        when(invertedIndexRepository.findByTermIdAndDocumentId(
                5L,
                10L
        )).thenReturn(Optional.empty());

        indexingService.indexDocument(document);

        ArgumentCaptor<InvertedIndex> captor =
                ArgumentCaptor.forClass(InvertedIndex.class);

        verify(invertedIndexRepository)
                .save(captor.capture());

        InvertedIndex index =
                captor.getValue();

        assertSame(term, index.getTerm());
        assertSame(document, index.getDocument());
        assertEquals(1, index.getTermFrequency());

        // FIXED: positions are now List<Integer>
        assertEquals(
                List.of(0),
                index.getPositions()
        );
    }

    @Test
    void shouldIncrementDocumentFrequency() {

        Document document = new Document();
        document.setId(1L);
        document.setContent("java");

        Term term = new Term();
        term.setId(5L);
        term.setTerm("java");
        term.setDocumentFrequency(3L);

        when(queryParserService.tokenize("java"))
                .thenReturn(List.of("java"));

        when(termRepository.findByTerm("java"))
                .thenReturn(Optional.of(term));

        when(invertedIndexRepository.findByTermIdAndDocumentId(
                5L,
                1L
        )).thenReturn(Optional.empty());

        indexingService.indexDocument(document);

        assertEquals(
                4L,
                term.getDocumentFrequency()
        );

        verify(termRepository)
                .save(term);
    }

    @Test
    void shouldSkipExistingInvertedIndexEntry() {

        Document document = new Document();
        document.setId(1L);
        document.setContent("java");

        Term term = new Term();
        term.setId(5L);
        term.setTerm("java");
        term.setDocumentFrequency(3L);

        InvertedIndex existingIndex =
                new InvertedIndex();

        existingIndex.setTerm(term);
        existingIndex.setDocument(document);
        existingIndex.setTermFrequency(1);

        when(queryParserService.tokenize("java"))
                .thenReturn(List.of("java"));

        when(termRepository.findByTerm("java"))
                .thenReturn(Optional.of(term));

        when(invertedIndexRepository.findByTermIdAndDocumentId(
                5L,
                1L
        )).thenReturn(Optional.of(existingIndex));

        indexingService.indexDocument(document);

        verify(invertedIndexRepository, never())
                .save(any(InvertedIndex.class));

        assertEquals(
                3L,
                term.getDocumentFrequency()
        );

        verify(termRepository, never())
                .save(term);
    }

    @Test
    void shouldReuseExistingTerm() {

        Document document = new Document();
        document.setId(1L);
        document.setContent("java");

        Term existingTerm = new Term();
        existingTerm.setId(10L);
        existingTerm.setTerm("java");
        existingTerm.setDocumentFrequency(2L);

        when(queryParserService.tokenize("java"))
                .thenReturn(List.of("java"));

        when(termRepository.findByTerm("java"))
                .thenReturn(Optional.of(existingTerm));

        when(invertedIndexRepository.findByTermIdAndDocumentId(
                10L,
                1L
        )).thenReturn(Optional.empty());

        indexingService.indexDocument(document);

        verify(termRepository)
                .findByTerm("java");

        verify(termRepository, never())
                .save(argThat(term ->
                        term.getTerm() != null
                                && term.getTerm().equals("java")
                                && term.getDocumentFrequency() == 0L
                ));

        verify(invertedIndexRepository)
                .save(any(InvertedIndex.class));

        assertEquals(
                3L,
                existingTerm.getDocumentFrequency()
        );
    }

    @Test
    void shouldReindexAllDocuments() {

        Document document1 = new Document();
        document1.setId(1L);
        document1.setContent("java");

        Document document2 = new Document();
        document2.setId(2L);
        document2.setContent("spring");

        when(documentRepository.findAll())
                .thenReturn(
                        List.of(
                                document1,
                                document2
                        )
                );

        when(queryParserService.tokenize(anyString()))
                .thenReturn(List.of());

        indexingService.reindexAll();

        verify(documentRepository)
                .findAll();

        verify(queryParserService)
                .tokenize("java");

        verify(queryParserService)
                .tokenize("spring");
    }

    @Test
    void shouldHandleEmptyTokenList() {

        Document document = new Document();
        document.setId(1L);
        document.setContent("!!!");

        when(queryParserService.tokenize("!!!"))
                .thenReturn(List.of());

        indexingService.indexDocument(document);

        verify(queryParserService)
                .tokenize("!!!");

        verifyNoInteractions(
                termRepository,
                invertedIndexRepository
        );
    }
}