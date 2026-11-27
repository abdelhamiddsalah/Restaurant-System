package com.example.restaurant_system.auth.dto;

import java.util.Set;
import java.util.UUID;

public record AuthResponse(
        String token,
        String tokenType,
        UUID userId,
        String username,
        Set<String> roles
) {}