package com.example.restaurant_system.menu.dto;

import jakarta.validation.constraints.NotNull;

public record AvailabilityRequest(
        @NotNull(message = "available is required")
        Boolean available
) {}