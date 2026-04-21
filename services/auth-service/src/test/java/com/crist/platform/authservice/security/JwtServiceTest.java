package com.crist.platform.authservice.security;

import com.crist.platform.authservice.entity.Role;
import com.crist.platform.authservice.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    @Test
    void generateAndValidateToken_shouldWork() {
        JwtService jwtService = new JwtService(
                "my-super-secret-jwt-key-2026-auth-service",
                3600000
        );

        User user = User.builder()
                .id(UUID.randomUUID())
                .email("admin@test.com")
                .password("encoded")
                .role(Role.ADMIN)
                .createdAt(Instant.now())
                .build();

        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertEquals(user.getId().toString(), jwtService.extractUsername(token));
        assertEquals("admin@test.com", jwtService.extractEmail(token));

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername("admin@test.com")
                .password("encoded")
                .authorities("ROLE_ADMIN")
                .build();

        assertTrue(jwtService.isTokenValid(token, userDetails));
    }
}