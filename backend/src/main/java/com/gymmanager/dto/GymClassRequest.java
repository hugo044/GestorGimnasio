package com.gymmanager.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record GymClassRequest(
        @NotBlank String name,
        String description,
        @NotBlank String instructor,
        @Min(1) int capacity,
        @NotNull LocalDateTime scheduledAt) {
}
