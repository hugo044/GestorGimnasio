package com.gymmanager.dto;

import com.gymmanager.model.Member;

import java.time.LocalDate;

public record MemberResponse(
        Long id,
        String name,
        String email,
        String phone,
        boolean active,
        LocalDate joinedAt) {

    public static MemberResponse from(Member m) {
        return new MemberResponse(m.getId(), m.getName(), m.getEmail(), m.getPhone(), m.isActive(), m.getJoinedAt());
    }
}
