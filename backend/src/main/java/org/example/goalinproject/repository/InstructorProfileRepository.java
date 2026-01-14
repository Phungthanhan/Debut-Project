package org.example.goalinproject.repository;

import org.example.goalinproject.entity.InstructorProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InstructorProfileRepository extends JpaRepository<InstructorProfile, Long> {
    Optional<InstructorProfile> findByUserId(Long userId);
}
