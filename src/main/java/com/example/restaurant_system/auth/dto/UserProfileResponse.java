package com.example.restaurant_system.auth.dto;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String username,
        String email,
        String fullName,
        String phone,
        Set<String> roles,
        Instant createdAt
) {}