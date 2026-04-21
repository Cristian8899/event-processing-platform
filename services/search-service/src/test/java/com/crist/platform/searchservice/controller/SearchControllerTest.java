package com.crist.platform.searchservice.controller;

import com.crist.platform.searchservice.config.SecurityConfig;
import com.crist.platform.searchservice.dto.SearchResult;
import com.crist.platform.searchservice.security.JwtAuthFilter;
import com.crist.platform.searchservice.service.EventSearchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.MvcResult.*;

@WebMvcTest(SearchController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(SecurityConfig.class)
class SearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventSearchService eventSearchService;

    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void search_shouldReturn200ForAdmin() throws Exception {
        when(eventSearchService.search("admin", "HIGH", "LOGIN_FAILED"))
                .thenReturn(List.of(
                        new SearchResult(
                                "1",
                                "sensor-1",
                                "LOGIN_FAILED",
                                "HIGH",
                                "{\"username\":\"admin\"}",
                                "PROCESSED",
                                95,
                                "Potential security threat detected",
                                "2026-04-21T01:00:00Z"
                        )
                ));

        mockMvc.perform(get("/search")
                        .param("query", "admin")
                        .param("severity", "HIGH")
                        .param("eventType", "LOGIN_FAILED")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].source").value("sensor-1"))
                .andExpect(jsonPath("$[0].severity").value("HIGH"));
    }

    @Test
    @WithMockUser(roles = {"ANALYST"})
    void search_shouldDenyAnalyst() throws Exception {
        Exception ex = org.junit.jupiter.api.Assertions.assertThrows(
                Exception.class,
                () -> mockMvc.perform(get("/search")
                        .param("query", "admin"))
        );

        assertTrue(ex.getMessage().contains("Access Denied"));
    }
}