package org.example.goalinproject.repository;

import org.example.goalinproject.entity.InstructorApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InstructorApplicationRepository extends JpaRepository<InstructorApplication, Long> {
    Optional<InstructorApplication> findByUserId(Long userId);
}
