package com.crist.platform.searchservice.dto;

public record SearchResult(
        String id,
        String source,
        String eventType,
        String severity,
        String payload,
        String status,
        Integer threatScore,
        String analysis,
        String createdAt
) {
}