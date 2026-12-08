package com.gymmanager.client.api;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Objetos de transferencia que reflejan el JSON de la API REST. */
public final class Dtos {

    private Dtos() {
    }

    public record Member(Long id, String name, String email, String phone, boolean active, LocalDate joinedAt) {
        @Override
        public String toString() {
            return name + " (" + email + ")";
        }
    }

    public record MemberRequest(String name, String email, String phone, boolean active) {
    }

    public record GymClass(Long id, String name, String description, String instructor,
                           int capacity, long booked, int available, LocalDateTime scheduledAt) {
        @Override
        public String toString() {
            return name + " - " + scheduledAt.toString().replace('T', ' ');
        }
    }

    public record GymClassRequest(String name, String description, String instructor,
                                  int capacity, LocalDateTime scheduledAt) {
    }

    public record Booking(Long id, Long memberId, String memberName, Long classId, String className,
                          LocalDateTime classScheduledAt, LocalDateTime createdAt) {
    }

    public record BookingRequest(Long memberId, Long classId) {
    }
}
