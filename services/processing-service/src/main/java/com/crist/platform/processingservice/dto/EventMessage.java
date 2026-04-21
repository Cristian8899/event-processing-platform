package com.crist.platform.processingservice.dto;

import com.crist.platform.processingservice.entity.EventStatus;
import com.crist.platform.processingservice.entity.Severity;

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