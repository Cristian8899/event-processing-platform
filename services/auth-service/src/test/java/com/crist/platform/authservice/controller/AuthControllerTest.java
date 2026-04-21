package com.crist.platform.authservice.controller;

import com.crist.platform.authservice.dto.AuthResponse;
import com.crist.platform.authservice.dto.LoginRequest;
import com.crist.platform.authservice.dto.RegisterRequest;
import com.crist.platform.authservice.entity.Role;
import com.crist.platform.authservice.security.CustomUserDetailsService;
import com.crist.platform.authservice.security.JwtService;
import com.crist.platform.authservice.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void register_shouldReturn200() throws Exception {
        RegisterRequest request = new RegisterRequest(
                "test@test.com",
                "password",
                Role.ADMIN
        );

        AuthResponse response = new AuthResponse(
                "token",
                new AuthResponse.UserResponse(
                        UUID.randomUUID(),
                        "test@test.com",
                        Role.ADMIN,
                        Instant.now()
                )
        );

        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token"))
                .andExpect(jsonPath("$.user.email").value("test@test.com"))
                .andExpect(jsonPath("$.user.role").value("ADMIN"));
    }

    @Test
    void login_shouldReturn200() throws Exception {
        LoginRequest request = new LoginRequest(
                "test@test.com",
                "password"
        );

        AuthResponse response = new AuthResponse(
                "token",
                new AuthResponse.UserResponse(
                        UUID.randomUUID(),
                        "test@test.com",
                        Role.ADMIN,
                        Instant.now()
                )
        );

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token"))
                .andExpect(jsonPath("$.user.email").value("test@test.com"));
    }
}