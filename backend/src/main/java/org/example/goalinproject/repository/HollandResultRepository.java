package org.example.goalinproject.repository;

import org.example.goalinproject.entity.HollandResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HollandResultRepository extends JpaRepository<HollandResult, Long> {
    Optional<HollandResult> findByAttemptId(Long attemptId);

    // --- [THÊM MỚI] Tìm theo ID của bài test DISC gốc thông qua sub-query ---
    @Query("SELECT r FROM HollandResult r WHERE r.attemptId IN (SELECT a.id FROM HollandTestAttempt a WHERE a.discAttemptId = :discAttemptId)")
    Optional<HollandResult> findByDiscAttemptId(@Param("discAttemptId") Long discAttemptId);

    @Query(value = "SELECT h.hollandCode FROM HollandResult h " +
            "JOIN HollandTestAttempt t ON h.attemptId = t.id " +
            "WHERE t.studentId = :studentId " +
            "ORDER BY t.completedAt DESC LIMIT 1")
    String findLatestHollandCodeByStudentId(@Param("studentId") Long studentId);
}
