package com.gymmanager.dto;

import jakarta.validation.constraints.NotNull;

public record BookingRequest(
        @NotNull Long memberId,
        @NotNull Long classId) {
}
