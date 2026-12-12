package com.jsearch.search.controller;

import com.jsearch.search.entity.ClickLog;
import com.jsearch.search.service.ClickLogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClickLogControllerTest {

    @Mock
    private ClickLogService clickLogService;

    private ClickLogController clickLogController;

    @BeforeEach
    void setUp() {

        clickLogController =
                new ClickLogController(
                        clickLogService
                );
    }

    // ---------------------------------------------------------
    // SUCCESSFUL CLICK
    // ---------------------------------------------------------

    @Test
    void shouldRecordClickSuccessfully() {

        ClickLog clickLog =
                new ClickLog();

        clickLog.setId(100L);

        LocalDateTime clickedAt =
                LocalDateTime.now();

        clickLog.setClickedAt(clickedAt);

        when(clickLogService.recordClick(
                10L,
                25L,
                1
        )).thenReturn(clickLog);

        ResponseEntity<ClickLogController.ClickResponse> response =
                clickLogController.recordClick(
                        10L,
                        25L,
                        1
                );

        assertNotNull(response);

        assertEquals(
                HttpStatus.CREATED,
                response.getStatusCode()
        );

        assertNotNull(
                response.getBody()
        );

        assertEquals(
                100L,
                response.getBody().id()
        );

        assertEquals(
                10L,
                response.getBody().queryLogId()
        );

        assertEquals(
                25L,
                response.getBody().documentId()
        );

        assertEquals(
                1,
                response.getBody().position()
        );

        assertEquals(
                clickedAt,
                response.getBody().clickedAt()
        );

        verify(clickLogService)
                .recordClick(
                        10L,
                        25L,
                        1
                );
    }

    // ---------------------------------------------------------
    // DIFFERENT RESULT POSITION
    // ---------------------------------------------------------

    @Test
    void shouldRecordClickForDifferentPosition() {

        ClickLog clickLog =
                new ClickLog();

        clickLog.setId(101L);

        LocalDateTime clickedAt =
                LocalDateTime.now();

        clickLog.setClickedAt(clickedAt);

        when(clickLogService.recordClick(
                20L,
                50L,
                5
        )).thenReturn(clickLog);

        ResponseEntity<ClickLogController.ClickResponse> response =
                clickLogController.recordClick(
                        20L,
                        50L,
                        5
                );

        assertEquals(
                HttpStatus.CREATED,
                response.getStatusCode()
        );

        assertNotNull(
                response.getBody()
        );

        assertEquals(
                101L,
                response.getBody().id()
        );

        assertEquals(
                20L,
                response.getBody().queryLogId()
        );

        assertEquals(
                50L,
                response.getBody().documentId()
        );

        assertEquals(
                5,
                response.getBody().position()
        );

        assertEquals(
                clickedAt,
                response.getBody().clickedAt()
        );

        verify(clickLogService)
                .recordClick(
                        20L,
                        50L,
                        5
                );
    }

    // ---------------------------------------------------------
    // SERVICE INTERACTION
    // ---------------------------------------------------------

    @Test
    void shouldCallClickLogServiceWithCorrectArguments() {

        ClickLog clickLog =
                new ClickLog();

        clickLog.setId(200L);

        clickLog.setClickedAt(
                LocalDateTime.now()
        );

        when(clickLogService.recordClick(
                99L,
                88L,
                2
        )).thenReturn(clickLog);

        clickLogController.recordClick(
                99L,
                88L,
                2
        );

        verify(clickLogService, times(1))
                .recordClick(
                        99L,
                        88L,
                        2
                );
    }
}