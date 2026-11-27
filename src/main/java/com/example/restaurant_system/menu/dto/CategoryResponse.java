package com.example.restaurant_system.menu.dto;

import java.util.UUID;

public record CategoryResponse(
        UUID id,
        String name,
        String description
) {}