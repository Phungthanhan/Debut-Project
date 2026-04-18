package org.example.goalinproject.repository;

import org.example.goalinproject.entity.UserTermAcceptance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserTermAcceptanceRepository extends JpaRepository<UserTermAcceptance, Long> {
    boolean existsByUserIdAndTermId(Long userId, Long termId);
}
