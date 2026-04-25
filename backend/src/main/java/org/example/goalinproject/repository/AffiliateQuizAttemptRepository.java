package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateQuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AffiliateQuizAttemptRepository extends JpaRepository<AffiliateQuizAttempt, Long> {
    // Kiểm tra user đã đỗ bài test của quiz này chưa
    boolean existsByUserIdAndQuizIdAndIsPassedTrue(Long userId, Long quizId);
    // Lấy bài thi có điểm cao nhất của User
    Optional<AffiliateQuizAttempt> findTopByUserIdOrderByScoreDesc(Long userId);
    // Đếm tổng số bài test mà User đã thi đỗ
    long countByUserIdAndIsPassedTrue(Long userId);
    // Kiểm tra xem User đã đậu bài test của Khóa học này chưa
    // Thêm dòng này vào trong interface AffiliateQuizAttemptRepository
    List<AffiliateQuizAttempt> findByStatusOrderByIdAsc(String status);

    boolean existsByUserIdAndQuizIdAndStatus(Long userId, Long quizId, String status);
    long countByIsPassedTrue();

    // 🔥 BỔ SUNG CHO ADMIN DASHBOARD: Lấy điểm trung bình toàn hệ thống
    @Query("SELECT AVG(a.score) FROM AffiliateQuizAttempt a")
    Double getAverageScoreGlobal();
    long countByStatus(String status);
    List<AffiliateQuizAttempt> findByUserIdInAndIsPassedTrue(List<Long> userIds);

    Optional<AffiliateQuizAttempt> findFirstByUserIdAndQuizIdAndStatusOrderByIdDesc(Long userId, Long quizId, String status);

}
