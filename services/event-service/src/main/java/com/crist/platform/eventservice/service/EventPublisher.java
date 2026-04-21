package com.crist.platform.eventservice.service;

import com.crist.platform.eventservice.dto.EventMessage;
import com.crist.platform.eventservice.entity.Event;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EventPublisher {

    private static final String TOPIC = "security.event.ingested";

    private final KafkaTemplate<String, EventMessage> kafkaTemplate;

    public void publish(Event event) {
        EventMessage message = new EventMessage(
                event.getId(),
                event.getSource(),
                event.getEventType(),
                event.getSeverity(),
                event.getPayload(),
                event.getStatus(),
                event.getCreatedAt(),
                0
        );

        kafkaTemplate.send(TOPIC, event.getId().toString(), message);
    }
}