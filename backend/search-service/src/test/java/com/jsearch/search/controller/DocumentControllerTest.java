package com.jsearch.search.controller;

import com.jsearch.search.dto.DocumentCreateRequest;
import com.jsearch.search.entity.Document;
import com.jsearch.search.service.DocumentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DocumentControllerTest {

    @Mock
    private DocumentService documentService;

    private DocumentController documentController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        documentController = new DocumentController(documentService);
    }

    @Test
    void shouldCreateDocumentSuccessfully() {

        DocumentCreateRequest request = new DocumentCreateRequest();
        request.setUrl("https://example.com");
        request.setTitle("Example Website");
        request.setContent("This is example content.");

        Document document = new Document();
        document.setUrl("https://example.com");
        document.setTitle("Example Website");
        document.setContent("This is example content.");

        when(documentService.createDocument(
                "https://example.com",
                "Example Website",
                "This is example content."
        )).thenReturn(document);

        ResponseEntity<Document> result =
                documentController.createDocument(request);

        assertEquals(201, result.getStatusCode().value());
        assertSame(document, result.getBody());

        verify(documentService).createDocument(
                "https://example.com",
                "Example Website",
                "This is example content."
        );
    }

    @Test
    void shouldPassRequestDataCorrectly() {

        DocumentCreateRequest request = new DocumentCreateRequest();
        request.setUrl("https://example.org");
        request.setTitle("Example");
        request.setContent("Sample content");

        Document document = new Document();

        when(documentService.createDocument(
                "https://example.org",
                "Example",
                "Sample content"
        )).thenReturn(document);

        documentController.createDocument(request);

        verify(documentService).createDocument(
                "https://example.org",
                "Example",
                "Sample content"
        );
    }

    @Test
    void shouldReturnCreatedDocument() {

        DocumentCreateRequest request = new DocumentCreateRequest();
        request.setUrl("https://jsearch.com");
        request.setTitle("JSearch");
        request.setContent("Search engine content");

        Document document = new Document();
        document.setUrl("https://jsearch.com");
        document.setTitle("JSearch");

        when(documentService.createDocument(
                "https://jsearch.com",
                "JSearch",
                "Search engine content"
        )).thenReturn(document);

        ResponseEntity<Document> result =
                documentController.createDocument(request);

        assertNotNull(result);
        assertEquals(201, result.getStatusCode().value());
        assertNotNull(result.getBody());
        assertSame(document, result.getBody());
    }

    @Test
    void shouldHandleNullTitle() {

        DocumentCreateRequest request = new DocumentCreateRequest();
        request.setUrl("https://example.com");
        request.setTitle(null);
        request.setContent("Content without title");

        Document document = new Document();
        document.setUrl("https://example.com");
        document.setContent("Content without title");

        when(documentService.createDocument(
                "https://example.com",
                null,
                "Content without title"
        )).thenReturn(document);

        ResponseEntity<Document> result =
                documentController.createDocument(request);

        assertEquals(201, result.getStatusCode().value());
        assertSame(document, result.getBody());

        verify(documentService).createDocument(
                "https://example.com",
                null,
                "Content without title"
        );
    }

    @Test
    void shouldPropagateServiceException() {

        DocumentCreateRequest request = new DocumentCreateRequest();
        request.setUrl("https://example.com");
        request.setTitle("Example");
        request.setContent("Content");

        when(documentService.createDocument(
                "https://example.com",
                "Example",
                "Content"
        )).thenThrow(
                new IllegalArgumentException("URL cannot be empty")
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> documentController.createDocument(request)
        );

        assertEquals("URL cannot be empty", exception.getMessage());

        verify(documentService).createDocument(
                "https://example.com",
                "Example",
                "Content"
        );
    }
}