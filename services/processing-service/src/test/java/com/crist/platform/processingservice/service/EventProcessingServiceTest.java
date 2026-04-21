package com.crist.platform.processingservice.service;

import com.crist.platform.processingservice.dto.EventMessage;
import com.crist.platform.processingservice.entity.Event;
import com.crist.platform.processingservice.entity.EventStatus;
import com.crist.platform.processingservice.entity.Severity;
import com.crist.platform.processingservice.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class EventProcessingServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private EventAnalysisService eventAnalysisService;

    @Mock
    private EventIndexingService eventIndexingService;

    @Mock
    private IdempotencyService idempotencyService;

    @InjectMocks
    private EventProcessingService eventProcessingService;

    private UUID eventId;
    private EventMessage message;
    private Event event;

    @BeforeEach
    void setUp() {
        eventId = UUID.randomUUID();

        message = new EventMessage(
                eventId,
                "sensor-1",
                "LOGIN_FAILED",
                Severity.HIGH,
                "{\"username\":\"admin\"}",
                EventStatus.RECEIVED,
                Instant.now(),
                0
        );

        event = Event.builder()
                .id(eventId)
                .source("sensor-1")
                .eventType("LOGIN_FAILED")
                .severity(Severity.HIGH)
                .payload("{\"username\":\"admin\"}")
                .status(EventStatus.RECEIVED)
                .createdAt(Instant.now())
                .build();
    }

    @Test
    void process_shouldSkipWhenAlreadyProcessed() {
        when(idempotencyService.isProcessed(eventId.toString())).thenReturn(true);

        eventProcessingService.process(message);

        verify(eventRepository, never()).findById(any());
        verify(eventIndexingService, never()).index(any());
    }

    @Test
    void process_shouldAnalyzeUpdateIndexAndMarkProcessed() {
        when(idempotencyService.isProcessed(eventId.toString())).thenReturn(false);
        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));
        when(eventAnalysisService.analyze(
                message.eventType(),
                message.severity(),
                message.payload()
        )).thenReturn(new EventAnalysisService.AnalysisResult(
                95,
                "Potential security threat detected"
        ));
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        eventProcessingService.process(message);

        assertEquals(EventStatus.PROCESSED, event.getStatus());
        assertEquals(95, event.getThreatScore());
        assertEquals("Potential security threat detected", event.getAnalysis());

        verify(eventRepository).save(event);
        verify(eventIndexingService).index(event);
        verify(idempotencyService).markProcessed(eventId.toString());
    }
}