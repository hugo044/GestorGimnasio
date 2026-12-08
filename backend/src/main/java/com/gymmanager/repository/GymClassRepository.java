package com.gymmanager.repository;

import com.gymmanager.model.GymClass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GymClassRepository extends JpaRepository<GymClass, Long> {

    List<GymClass> findAllByOrderByScheduledAtAsc();
}
