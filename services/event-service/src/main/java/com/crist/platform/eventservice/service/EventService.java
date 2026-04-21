package com.crist.platform.eventservice.service;

import com.crist.platform.eventservice.dto.CreateEventRequest;
import com.crist.platform.eventservice.entity.Event;
import com.crist.platform.eventservice.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final EventPublisher eventPublisher;

    public Event createEvent(CreateEventRequest request) {
        Event event = Event.builder()
                .source(request.source())
                .eventType(request.eventType())
                .severity(request.severity())
                .payload(request.payload())
                .build();

        Event savedEvent = eventRepository.save(event);
        eventPublisher.publish(savedEvent);

        return savedEvent;
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }
}