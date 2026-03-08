package org.example.goalinproject.repository;

import org.example.goalinproject.entity.HollandTestAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HollandTestAttemptRepository extends JpaRepository<HollandTestAttempt, Long> {

    // Tìm kiếm xem bài DISC này đã từng tạo phiên làm Holland chưa (chống spam / F5 tạo lại)
    Optional<HollandTestAttempt> findByDiscAttemptId(Long discAttemptId);
}
