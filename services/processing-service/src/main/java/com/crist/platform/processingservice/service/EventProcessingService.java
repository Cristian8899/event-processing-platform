package com.crist.platform.processingservice.service;

import com.crist.platform.processingservice.dto.EventMessage;
import com.crist.platform.processingservice.entity.Event;
import com.crist.platform.processingservice.entity.EventStatus;
import com.crist.platform.processingservice.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EventProcessingService {

    private final EventRepository eventRepository;
    private final EventAnalysisService eventAnalysisService;
    private final EventIndexingService eventIndexingService;
    private final IdempotencyService idempotencyService;

    public void process(EventMessage message) {
        String eventId = message.id().toString();

        if (idempotencyService.isProcessed(eventId)) {
            return;
        }

        EventAnalysisService.AnalysisResult result =
                eventAnalysisService.analyze(
                        message.eventType(),
                        message.severity(),
                        message.payload()
                );

        Event event = eventRepository.findById(message.id())
                .orElseThrow(() -> new IllegalStateException("Event not found: " + message.id()));

        event.setStatus(EventStatus.PROCESSED);
        event.setThreatScore(result.threatScore());
        event.setAnalysis(result.analysis());

        Event savedEvent = eventRepository.save(event);
        eventIndexingService.index(savedEvent);
        idempotencyService.markProcessed(eventId);
    }
}