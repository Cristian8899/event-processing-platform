package com.crist.platform.eventservice.dto;

import com.crist.platform.eventservice.entity.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateEventRequest(
        @NotBlank
        String source,

        @NotBlank
        String eventType,

        @NotNull
        Severity severity,

        @NotBlank
        String payload
) {
}