package com.crist.platform.processingservice.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.crist.platform.processingservice.entity.Event;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EventIndexingService {

    private final ElasticsearchClient elasticsearchClient;

    public void index(Event event) {
        Map<String, Object> document = new HashMap<>();
        document.put("id", event.getId().toString());
        document.put("source", event.getSource());
        document.put("eventType", event.getEventType());
        document.put("severity", event.getSeverity().name());
        document.put("payload", event.getPayload());
        document.put("status", event.getStatus().name());
        document.put("threatScore", event.getThreatScore());
        document.put("analysis", event.getAnalysis());
        document.put("createdAt", event.getCreatedAt().toString());

        try {
            elasticsearchClient.index(i -> i
                    .index("security-events")
                    .id(event.getId().toString())
                    .document(document)
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to index event in Elasticsearch", e);
        }
    }
}