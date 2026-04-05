package org.example.goalinproject.repository;

import org.example.goalinproject.entity.FeedbackResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackResponseRepository extends JpaRepository<FeedbackResponse, Long> {
    List<FeedbackResponse> findByClassId(Long classId);
    List<FeedbackResponse> findByInstructorId(Long instructorId);
    Optional<FeedbackResponse> findByStudentIdAndClassId(Long studentId, Long classId);
    boolean existsByFormId(Long formId);
    Optional<FeedbackResponse> findByStudentIdAndClassIdAndTargetType(Long studentId, Long classId, String targetType);
    @Query(value = "SELECT COUNT(*) FROM feedback_responses WHERE EXTRACT(MONTH FROM created_at) = EXTRACT(MONTH FROM CURRENT_DATE) AND EXTRACT(YEAR FROM created_at) = EXTRACT(YEAR FROM CURRENT_DATE)", nativeQuery = true)
    long countFeedbacksThisMonth();

    // 2. Lấy danh sách bài nộp mới nhất
    @Query("SELECT r FROM FeedbackResponse r ORDER BY r.createdAt DESC")
    List<FeedbackResponse> findRecentResponses(Pageable pageable);

    // Lấy TOP Lớp học/Coaching có điểm cao nhất
    @Query("SELECT r.classId, r.targetType, COUNT(DISTINCT r.id), AVG(a.rating) " +
            "FROM FeedbackResponse r JOIN FeedbackAnswer a ON r.id = a.feedbackResponseId " +
            "WHERE a.rating > 0 AND a.targetId IS NULL " +
            "GROUP BY r.classId, r.targetType " +
            "ORDER BY AVG(a.rating) DESC, COUNT(DISTINCT r.id) DESC")
    List<Object[]> findTopClasses(Pageable pageable);

    // Lấy TOP Mentor/Giảng viên có điểm cao nhất
    @Query("SELECT a.targetId, COUNT(DISTINCT r.id), AVG(a.rating) " +
            "FROM FeedbackResponse r JOIN FeedbackAnswer a ON r.id = a.feedbackResponseId " +
            "WHERE a.rating > 0 AND a.targetId IS NOT NULL " +
            "GROUP BY a.targetId " +
            "ORDER BY AVG(a.rating) DESC, COUNT(DISTINCT r.id) DESC")
    List<Object[]> findTopInstructors(Pageable pageable);
}
