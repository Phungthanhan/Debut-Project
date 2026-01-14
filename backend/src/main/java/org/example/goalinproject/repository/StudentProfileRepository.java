package org.example.goalinproject.repository;

import org.example.goalinproject.entity.StudentProfiles;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentProfileRepository extends JpaRepository<StudentProfiles, Long> {
    Optional<StudentProfiles> findByUserId(Long userId);
}
