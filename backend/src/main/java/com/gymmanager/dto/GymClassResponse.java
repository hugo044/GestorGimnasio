package com.gymmanager.dto;

import com.gymmanager.model.GymClass;

import java.time.LocalDateTime;

public record GymClassResponse(
        Long id,
        String name,
        String description,
        String instructor,
        int capacity,
        long booked,
        int available,
        LocalDateTime scheduledAt) {

    public static GymClassResponse from(GymClass c, long booked) {
        int available = (int) Math.max(0, c.getCapacity() - booked);
        return new GymClassResponse(c.getId(), c.getName(), c.getDescription(), c.getInstructor(),
                c.getCapacity(), booked, available, c.getScheduledAt());
    }
}
