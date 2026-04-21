package com.crist.platform.authservice.dto;

import com.crist.platform.authservice.entity.Role;

import java.time.Instant;
import java.util.UUID;

public record AuthResponse(
        String token,
        UserResponse user
) {
    public record UserResponse(
            UUID id,
            String email,
            Role role,
            Instant createdAt
    ) {
    }
}