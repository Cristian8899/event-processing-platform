package com.crist.platform.searchservice.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import com.crist.platform.searchservice.dto.SearchResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EventSearchService {

    private final ElasticsearchClient elasticsearchClient;

    public List<SearchResult> search(String query, String severity, String eventType) {
        try {
            SearchResponse<Map> response = elasticsearchClient.search(s -> s
                            .index("security-events")
                            .query(q -> q
                                    .bool(b -> {
                                        if (query != null && !query.isBlank()) {
                                            b.must(m -> m
                                                    .multiMatch(mm -> mm
                                                            .query(query)
                                                            .fields("eventType", "severity", "analysis", "source", "payload")
                                                    )
                                            );
                                        }

                                        if (severity != null && !severity.isBlank()) {
                                            b.must(m -> m.term(t -> t.field("severity").value(severity)));
                                        }

                                        if (eventType != null && !eventType.isBlank()) {
                                            b.must(m -> m.term(t -> t.field("eventType").value(eventType)));
                                        }

                                        return b;
                                    })
                            ),
                    Map.class
            );

            List<SearchResult> results = new ArrayList<>();

            for (var hit : response.hits().hits()) {
                Map source = hit.source();
                if (source == null) {
                    continue;
                }

                results.add(new SearchResult(
                        value(source.get("id")),
                        value(source.get("source")),
                        value(source.get("eventType")),
                        value(source.get("severity")),
                        value(source.get("payload")),
                        value(source.get("status")),
                        source.get("threatScore") == null ? null : Integer.valueOf(source.get("threatScore").toString()),
                        value(source.get("analysis")),
                        value(source.get("createdAt"))
                ));
            }

            return results;
        } catch (IOException e) {
            throw new RuntimeException("Failed to search Elasticsearch", e);
        }
    }

    private String value(Object obj) {
        return obj == null ? null : obj.toString();
    }
}