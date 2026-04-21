package com.crist.platform.eventservice.controller;

import com.crist.platform.eventservice.dto.CreateEventRequest;
import com.crist.platform.eventservice.entity.Event;
import com.crist.platform.eventservice.entity.EventStatus;
import com.crist.platform.eventservice.entity.Severity;
import com.crist.platform.eventservice.security.JwtAuthFilter;
import com.crist.platform.eventservice.service.EventService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(com.crist.platform.eventservice.config.SecurityConfig.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EventService eventService;

    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void create_shouldReturn200() throws Exception {
        CreateEventRequest request = new CreateEventRequest(
                "sensor-1",
                "LOGIN_FAILED",
                Severity.HIGH,
                "{\"username\":\"admin\"}"
        );

        Event response = Event.builder()
                .id(UUID.randomUUID())
                .source("sensor-1")
                .eventType("LOGIN_FAILED")
                .severity(Severity.HIGH)
                .payload("{\"username\":\"admin\"}")
                .status(EventStatus.RECEIVED)
                .createdAt(Instant.now())
                .build();

        when(eventService.createEvent(any(CreateEventRequest.class))).thenReturn(response);

        mockMvc.perform(post("/events")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.source").value("sensor-1"))
                .andExpect(jsonPath("$.eventType").value("LOGIN_FAILED"));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void getAll_shouldReturn200() throws Exception {
        when(eventService.getAllEvents()).thenReturn(List.of(
                Event.builder()
                        .id(UUID.randomUUID())
                        .source("sensor-1")
                        .eventType("LOGIN_FAILED")
                        .severity(Severity.HIGH)
                        .payload("{}")
                        .status(EventStatus.PROCESSED)
                        .createdAt(Instant.now())
                        .build()
        ));

        mockMvc.perform(get("/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].source").value("sensor-1"));
    }
}