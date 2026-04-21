package com.crist.platform.searchservice.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.HitsMetadata;
import com.crist.platform.searchservice.dto.SearchResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class EventSearchServiceTest {

    @Mock
    private ElasticsearchClient elasticsearchClient;

    @InjectMocks
    private EventSearchService eventSearchService;

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void search_shouldReturnEmptyList_whenNoResults() throws Exception {
        SearchResponse<Map> response = mock(SearchResponse.class);
        HitsMetadata<Map> hitsMetadata = mock(HitsMetadata.class);

        doReturn(hitsMetadata).when(response).hits();
        doReturn(Collections.emptyList()).when(hitsMetadata).hits();

        doReturn(response)
                .when(elasticsearchClient)
                .search(org.mockito.ArgumentMatchers.<java.util.function.Function<
                                co.elastic.clients.elasticsearch.core.SearchRequest.Builder,
                                co.elastic.clients.util.ObjectBuilder<co.elastic.clients.elasticsearch.core.SearchRequest>>>any(),
                        eq(Map.class));

        List<SearchResult> results = eventSearchService.search("test", "HIGH", "LOGIN");

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    @Test
    void search_shouldThrowRuntimeException_whenElasticFails() throws Exception {
        doThrow(new IOException("boom"))
                .when(elasticsearchClient)
                .search(org.mockito.ArgumentMatchers.<java.util.function.Function<
                                co.elastic.clients.elasticsearch.core.SearchRequest.Builder,
                                co.elastic.clients.util.ObjectBuilder<co.elastic.clients.elasticsearch.core.SearchRequest>>>any(),
                        eq(Map.class));

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> eventSearchService.search("test", "HIGH", "LOGIN")
        );

        assertNotNull(ex.getMessage());
        assertTrue(
                ex.getMessage().contains("Elasticsearch") ||
                        ex.getCause() instanceof IOException
        );
    }
}