package org.example.goalinproject.repository;

import org.example.goalinproject.entity.FeedbackResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.example.goalinproject.profiles_roles.dto.response.FeedbackDashboardProjection.*;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackResponseRepository extends JpaRepository<FeedbackResponse, Long> {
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
    @Query("SELECT r FROM FeedbackResponse r " +
            "JOIN StudentProfiles sp ON r.studentId = sp.user.id " +
            "WHERE r.classId = :classId " +
            "AND (COALESCE(:searchStudent, '') = '' OR LOWER(sp.fullName) LIKE CONCAT('%', LOWER(:searchStudent), '%'))") // 🌟 ĐÃ SỬA: Dùng COALESCE để chiều lòng PostgreSQL
    Page<FeedbackResponse> findByClassAndFilters(
            @Param("classId") Long classId,
            @Param("searchStudent") String searchStudent,
            Pageable pageable
    );

    @Query("SELECT r FROM FeedbackResponse r " +
            "JOIN StudentProfiles sp ON r.studentId = sp.user.id " +
            "WHERE r.instructorId = :instructorId " +
            "AND (COALESCE(:searchStudent, '') = '' OR LOWER(sp.fullName) LIKE CONCAT('%', LOWER(:searchStudent), '%'))") // 🌟 ĐÃ SỬA: Dùng COALESCE để chiều lòng PostgreSQL
    Page<FeedbackResponse> findByInstructorAndFilters(
            @Param("instructorId") Long instructorId,
            @Param("searchStudent") String searchStudent,
            Pageable pageable
    );
    @Query("SELECT COUNT(r) FROM FeedbackResponse r")
    long countTotalFeedbacks();

    // 3. Điểm trung bình của TẤT CẢ các lớp
    @Query(value = "SELECT AVG(a.rating) FROM feedback_answers a JOIN feedback_responses r ON a.feedback_response_id = r.id WHERE r.class_id IS NOT NULL AND a.rating > 0", nativeQuery = true)
    Double getAverageClassRating();

    // 4. Điểm trung bình của TẤT CẢ giảng viên
    @Query(value = "SELECT AVG(a.rating) FROM feedback_answers a JOIN feedback_responses r ON a.feedback_response_id = r.id WHERE r.instructor_id IS NOT NULL AND a.rating > 0", nativeQuery = true)
    Double getAverageInstructorRating();

    // 5. Lấy TOP 10 Lớp học có điểm cao nhất
    @Query(value = "SELECT c.id AS id, c.title AS name, " +
            "CASE WHEN c.class_type_id = 3 THEN 'WORKSHOP' ELSE 'CLASS' END AS type, " +
            "COUNT(DISTINCT r.id) AS totalFeedbacks, " +
            "ROUND(CAST(AVG(a.rating) AS numeric), 1) AS avgRating " + // 🌟 SỬA DÒNG NÀY
            "FROM feedback_responses r " +
            "JOIN classes c ON r.class_id = c.id " +
            "LEFT JOIN feedback_answers a ON r.id = a.feedback_response_id AND a.rating > 0 " +
            "GROUP BY c.id, c.title, c.class_type_id " +
            "ORDER BY avgRating DESC, totalFeedbacks DESC LIMIT 10", nativeQuery = true)
    List<ClassStat> getTopClasses();

    // 6. Lấy TOP 10 Giảng viên có điểm cao nhất (Lấy tên từ bảng instructor_profile)
    @Query(value = "SELECT ip.user_id AS id, ip.full_name AS name, " +
            "COALESCE((SELECT r.name FROM roles r JOIN user_roles ur ON r.id = ur.role_id WHERE ur.user_id = ip.user_id LIMIT 1), 'Giảng viên') AS role, " +
            "COUNT(DISTINCT res.id) AS totalFeedbacks, " +
            "ROUND(CAST(AVG(a.rating) AS numeric), 1) AS avgRating " +
            "FROM feedback_responses res " +
            "JOIN instructor_profiles ip ON res.instructor_id = ip.user_id " + // JOIN vào bảng Profile giảng viên
            "LEFT JOIN feedback_answers a ON res.id = a.feedback_response_id AND a.rating > 0 " +
            "GROUP BY ip.user_id, ip.full_name " +
            "ORDER BY avgRating DESC, totalFeedbacks DESC LIMIT 10", nativeQuery = true)
    List<InstructorStat> getTopInstructors();

    // 7. Lấy 10 Feedback mới nhất (Lấy tên học viên từ student_profiles và giảng viên từ instructor_profile)
    @Query(value = "SELECT res.id AS id, sp.full_name AS studentName, " +
            "COALESCE(c.title, ip.full_name, res.target_type) AS targetName, " +
            "ROUND(CAST(AVG(a.rating) AS numeric), 1) AS rating, " +
            "res.created_at AS date " +
            "FROM feedback_responses res " +
            "JOIN student_profiles sp ON res.student_id = sp.user_id " + // Lấy tên học viên từ bảng Profile
            "LEFT JOIN classes c ON res.class_id = c.id " +
            "LEFT JOIN instructor_profiles ip ON res.instructor_id = ip.user_id " + // Lấy tên giảng viên từ bảng Profile
            "LEFT JOIN feedback_answers a ON res.id = a.feedback_response_id AND a.rating > 0 " +
            "GROUP BY res.id, sp.full_name, c.title, ip.full_name, res.target_type, res.created_at " +
            "ORDER BY res.created_at DESC LIMIT 10", nativeQuery = true)
    List<RecentFeedback> getRecentFeedbacks();

    // 8. Lấy feedback mới nhất của riêng 1 giảng viên (Dùng cho Dashboard Instructor)
    @Query(value = "SELECT sp.full_name AS studentName, " +
            "COALESCE(c.title, 'Lớp Coaching') AS courseTitle, " +
            "ROUND(CAST(AVG(a.rating) AS numeric), 1) AS rating, " +
            "(SELECT a2.note FROM feedback_answers a2 WHERE a2.feedback_response_id = res.id AND a2.note IS NOT NULL AND TRIM(a2.note) != '' LIMIT 1) AS comment " +
            "FROM feedback_responses res " +
            "JOIN student_profiles sp ON res.student_id = sp.user_id " +
            "LEFT JOIN classes c ON res.class_id = c.id " +
            "LEFT JOIN feedback_answers a ON res.id = a.feedback_response_id AND a.rating > 0 " +
            "WHERE res.instructor_id = :instructorId " +
            "GROUP BY res.id, sp.full_name, c.title, res.created_at " +
            "ORDER BY res.created_at DESC LIMIT 5", nativeQuery = true)
    List<InstructorRecentFeedback> getRecentFeedbacksByInstructorId(@Param("instructorId") Long instructorId);

    @Query(value = "SELECT AVG(a.rating) FROM feedback_answers a " +
            "JOIN feedback_responses r ON a.feedback_response_id = r.id " +
            "WHERE r.instructor_id = :instructorId AND a.rating > 0",
            nativeQuery = true)
    Double getAverageRatingByInstructorId(@Param("instructorId") Long instructorId);
}
