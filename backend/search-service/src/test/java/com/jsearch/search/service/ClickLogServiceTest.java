package com.jsearch.search.service;

import com.jsearch.search.entity.ClickLog;
import com.jsearch.search.entity.Document;
import com.jsearch.search.entity.QueryLog;
import com.jsearch.search.repository.ClickLogRepository;
import com.jsearch.search.repository.DocumentRepository;
import com.jsearch.search.repository.QueryLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClickLogServiceTest {

    @Mock
    private ClickLogRepository clickLogRepository;

    @Mock
    private QueryLogRepository queryLogRepository;

    @Mock
    private DocumentRepository documentRepository;

    private ClickLogService clickLogService;

    @BeforeEach
    void setUp() {

        clickLogService = new ClickLogService(
                clickLogRepository,
                queryLogRepository,
                documentRepository
        );
    }

    // ---------------------------------------------------------
    // SUCCESSFUL CLICK
    // ---------------------------------------------------------

    @Test
    void shouldRecordClickSuccessfully() {

        QueryLog queryLog = new QueryLog();
        queryLog.setId(10L);
        queryLog.setQueryText("java");

        Document document = mock(Document.class);

        when(queryLogRepository.findById(10L))
                .thenReturn(Optional.of(queryLog));

        when(documentRepository.findById(25L))
                .thenReturn(Optional.of(document));

        when(clickLogRepository.save(any(ClickLog.class)))
                .thenAnswer(invocation -> {

                    ClickLog clickLog =
                            invocation.getArgument(0);

                    clickLog.setId(100L);

                    return clickLog;
                });

        ClickLog result =
                clickLogService.recordClick(
                        10L,
                        25L,
                        1
                );

        assertNotNull(result);

        assertEquals(
                100L,
                result.getId()
        );

        assertEquals(
                queryLog,
                result.getQueryLog()
        );

        assertEquals(
                document,
                result.getDocument()
        );

        assertEquals(
                1,
                result.getPosition()
        );

        assertNotNull(
                result.getClickedAt()
        );

        verify(queryLogRepository)
                .findById(10L);

        verify(documentRepository)
                .findById(25L);

        verify(clickLogRepository)
                .save(any(ClickLog.class));
    }

    // ---------------------------------------------------------
    // VERIFY SAVED DATA
    // ---------------------------------------------------------

    @Test
    void shouldSaveCorrectClickLogData() {

        QueryLog queryLog = new QueryLog();
        queryLog.setId(10L);
        queryLog.setQueryText("spring boot");

        Document document = mock(Document.class);

        when(queryLogRepository.findById(10L))
                .thenReturn(Optional.of(queryLog));

        when(documentRepository.findById(25L))
                .thenReturn(Optional.of(document));

        when(clickLogRepository.save(any(ClickLog.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        clickLogService.recordClick(
                10L,
                25L,
                3
        );

        ArgumentCaptor<ClickLog> captor =
                ArgumentCaptor.forClass(ClickLog.class);

        verify(clickLogRepository)
                .save(captor.capture());

        ClickLog savedClick =
                captor.getValue();

        assertEquals(
                queryLog,
                savedClick.getQueryLog()
        );

        assertEquals(
                document,
                savedClick.getDocument()
        );

        assertEquals(
                3,
                savedClick.getPosition()
        );

        assertNotNull(
                savedClick.getClickedAt()
        );
    }

    // ---------------------------------------------------------
    // QUERY LOG NOT FOUND
    // ---------------------------------------------------------

    @Test
    void shouldThrowExceptionWhenQueryLogDoesNotExist() {

        when(queryLogRepository.findById(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> clickLogService.recordClick(
                                999L,
                                25L,
                                1
                        )
                );

        assertTrue(
                exception.getMessage()
                        .contains("Query log not found")
        );

        verify(queryLogRepository)
                .findById(999L);

        verifyNoInteractions(
                documentRepository,
                clickLogRepository
        );
    }

    // ---------------------------------------------------------
    // DOCUMENT NOT FOUND
    // ---------------------------------------------------------

    @Test
    void shouldThrowExceptionWhenDocumentDoesNotExist() {

        QueryLog queryLog = new QueryLog();
        queryLog.setId(10L);

        when(queryLogRepository.findById(10L))
                .thenReturn(Optional.of(queryLog));

        when(documentRepository.findById(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> clickLogService.recordClick(
                                10L,
                                999L,
                                1
                        )
                );

        assertTrue(
                exception.getMessage()
                        .contains("Document not found")
        );

        verify(queryLogRepository)
                .findById(10L);

        verify(documentRepository)
                .findById(999L);

        verifyNoInteractions(
                clickLogRepository
        );
    }

    // ---------------------------------------------------------
    // NULL QUERY LOG ID
    // ---------------------------------------------------------

    @Test
    void shouldRejectNullQueryLogId() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> clickLogService.recordClick(
                                null,
                                25L,
                                1
                        )
                );

        assertEquals(
                "queryLogId is required",
                exception.getMessage()
        );

        verifyNoInteractions(
                queryLogRepository,
                documentRepository,
                clickLogRepository
        );
    }

    // ---------------------------------------------------------
    // NULL DOCUMENT ID
    // ---------------------------------------------------------

    @Test
    void shouldRejectNullDocumentId() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> clickLogService.recordClick(
                                10L,
                                null,
                                1
                        )
                );

        assertEquals(
                "documentId is required",
                exception.getMessage()
        );

        verifyNoInteractions(
                queryLogRepository,
                documentRepository,
                clickLogRepository
        );
    }

    // ---------------------------------------------------------
    // NULL POSITION
    // ---------------------------------------------------------

    @Test
    void shouldRejectNullPosition() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> clickLogService.recordClick(
                                10L,
                                25L,
                                null
                        )
                );

        assertEquals(
                "position must be greater than or equal to 1",
                exception.getMessage()
        );

        verifyNoInteractions(
                queryLogRepository,
                documentRepository,
                clickLogRepository
        );
    }

    // ---------------------------------------------------------
    // ZERO POSITION
    // ---------------------------------------------------------

    @Test
    void shouldRejectZeroPosition() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> clickLogService.recordClick(
                                10L,
                                25L,
                                0
                        )
                );

        assertEquals(
                "position must be greater than or equal to 1",
                exception.getMessage()
        );

        verifyNoInteractions(
                queryLogRepository,
                documentRepository,
                clickLogRepository
        );
    }

    // ---------------------------------------------------------
    // NEGATIVE POSITION
    // ---------------------------------------------------------

    @Test
    void shouldRejectNegativePosition() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> clickLogService.recordClick(
                                10L,
                                25L,
                                -1
                        )
                );

        assertEquals(
                "position must be greater than or equal to 1",
                exception.getMessage()
        );

        verifyNoInteractions(
                queryLogRepository,
                documentRepository,
                clickLogRepository
        );
    }

    // ---------------------------------------------------------
    // CLICK LOG SAVE FAILURE
    // ---------------------------------------------------------

    @Test
    void shouldPropagateClickLogSaveFailure() {

        QueryLog queryLog = new QueryLog();
        queryLog.setId(10L);

        Document document = mock(Document.class);

        when(queryLogRepository.findById(10L))
                .thenReturn(Optional.of(queryLog));

        when(documentRepository.findById(25L))
                .thenReturn(Optional.of(document));

        when(clickLogRepository.save(any(ClickLog.class)))
                .thenThrow(
                        new RuntimeException("Database error")
                );

        RuntimeException exception =
                assertThrows(
                        RuntimeException.class,
                        () -> clickLogService.recordClick(
                                10L,
                                25L,
                                1
                        )
                );

        assertEquals(
                "Database error",
                exception.getMessage()
        );

        verify(clickLogRepository)
                .save(any(ClickLog.class));
    }
}