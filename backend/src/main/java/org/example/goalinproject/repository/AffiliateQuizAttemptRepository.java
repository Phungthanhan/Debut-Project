package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateQuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AffiliateQuizAttemptRepository extends JpaRepository<AffiliateQuizAttempt, Long> {

    boolean existsByUserIdAndQuizIdAndIsPassedTrue(Long userId, Long quizId);

    Optional<AffiliateQuizAttempt> findTopByUserIdOrderByScoreDesc(Long userId);

    long countByUserIdAndIsPassedTrue(Long userId);

    List<AffiliateQuizAttempt> findByStatusOrderByIdAsc(String status);

    boolean existsByUserIdAndQuizIdAndStatus(Long userId, Long quizId, String status);

    long countByIsPassedTrue();

    @Query("SELECT AVG(a.score) FROM AffiliateQuizAttempt a")
    Double getAverageScoreGlobal();

    long countByStatus(String status);

    List<AffiliateQuizAttempt> findByUserIdInAndIsPassedTrue(List<Long> userIds);

    Optional<AffiliateQuizAttempt> findFirstByUserIdAndQuizIdAndStatusOrderByIdDesc(Long userId, Long quizId, String status);

    // 🌟 Các hàm phục vụ tính năng Phân luồng Ôn tập & Review bài thi
    boolean existsByUserIdAndQuizIdAndStatusIn(Long userId, Long quizId, List<String> statuses);

    List<AffiliateQuizAttempt> findByStatusAndIsPracticeFalseOrderByIdAsc(String status);

    // 🌟 ĐÃ SỬA: Trả về Optional<AffiliateQuizAttempt> thay vì ScopedValue
    Optional<AffiliateQuizAttempt> findFirstByUserIdAndQuizIdAndIsPracticeFalseAndStatusInOrderByIdDesc(Long userId, Long quizId, List<String> statuses);
}