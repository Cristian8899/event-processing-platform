package com.crist.platform.eventservice.dto;

import com.crist.platform.eventservice.entity.EventStatus;
import com.crist.platform.eventservice.entity.Severity;

import java.time.Instant;
import java.util.UUID;

public record EventMessage(
        UUID id,
        String source,
        String eventType,
        Severity severity,
        String payload,
        EventStatus status,
        Instant createdAt,
        Integer retryCount
) {
}