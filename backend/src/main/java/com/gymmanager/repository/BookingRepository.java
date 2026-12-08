package com.gymmanager.repository;

import com.gymmanager.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    long countByGymClassId(Long classId);

    boolean existsByMemberIdAndGymClassId(Long memberId, Long classId);

    List<Booking> findByMemberId(Long memberId);

    List<Booking> findByGymClassId(Long classId);

    void deleteByMemberId(Long memberId);

    void deleteByGymClassId(Long classId);
}
