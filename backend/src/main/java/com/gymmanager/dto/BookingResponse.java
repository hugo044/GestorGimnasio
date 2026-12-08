package com.gymmanager.dto;

import com.gymmanager.model.Booking;

import java.time.LocalDateTime;

public record BookingResponse(
        Long id,
        Long memberId,
        String memberName,
        Long classId,
        String className,
        LocalDateTime classScheduledAt,
        LocalDateTime createdAt) {

    public static BookingResponse from(Booking b) {
        return new BookingResponse(
                b.getId(),
                b.getMember().getId(),
                b.getMember().getName(),
                b.getGymClass().getId(),
                b.getGymClass().getName(),
                b.getGymClass().getScheduledAt(),
                b.getCreatedAt());
    }
}
