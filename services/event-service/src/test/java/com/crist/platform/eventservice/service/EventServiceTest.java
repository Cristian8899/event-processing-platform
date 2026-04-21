package com.crist.platform.eventservice.service;

import com.crist.platform.eventservice.dto.CreateEventRequest;
import com.crist.platform.eventservice.entity.Event;
import com.crist.platform.eventservice.entity.Severity;
import com.crist.platform.eventservice.repository.EventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private EventService eventService;

    @Test
    void createEvent_shouldSaveAndPublish() {
        CreateEventRequest request = new CreateEventRequest(
                "sensor-1",
                "LOGIN_FAILED",
                Severity.HIGH,
                "{\"username\":\"admin\"}"
        );

        Event savedEvent = Event.builder()
                .id(UUID.randomUUID())
                .source(request.source())
                .eventType(request.eventType())
                .severity(request.severity())
                .payload(request.payload())
                .build();

        when(eventRepository.save(any(Event.class))).thenReturn(savedEvent);

        Event result = eventService.createEvent(request);

        assertNotNull(result);
        assertEquals("sensor-1", result.getSource());
        verify(eventRepository).save(any(Event.class));
        verify(eventPublisher).publish(savedEvent);
    }

    @Test
    void getAllEvents_shouldReturnList() {
        when(eventRepository.findAll()).thenReturn(List.of(
                Event.builder()
                        .id(UUID.randomUUID())
                        .source("sensor-1")
                        .eventType("LOGIN_FAILED")
                        .severity(Severity.HIGH)
                        .payload("{}")
                        .build()
        ));

        List<Event> events = eventService.getAllEvents();

        assertEquals(1, events.size());
        verify(eventRepository).findAll();
    }
}