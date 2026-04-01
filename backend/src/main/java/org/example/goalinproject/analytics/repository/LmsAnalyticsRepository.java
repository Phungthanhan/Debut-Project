package org.example.goalinproject.analytics.repository;

import org.example.goalinproject.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public interface LmsAnalyticsRepository extends JpaRepository<User, Long> {

    // 1. THỐNG KÊ KHÓA HỌC: Khóa học bắt buộc nào đang bị ngó lơ nhiều nhất?
    // Giả định khóa bắt buộc (is_mandatory = true) thì TOÀN BỘ User 'ACTIVE' đều phải học.
    @Query(value = """
        SELECT 
            c.id AS courseId, 
            c.title AS courseTitle,
            (SELECT COUNT(*) FROM users WHERE status = 'ACTIVE') AS totalActiveUsers,
            (SELECT COUNT(DISTINCT cp.user_id) 
             FROM affiliate_course_progress cp 
             JOIN affiliate_lessons l ON cp.lesson_id = l.id
             WHERE cp.status = 'COMPLETED' AND l.course_id = c.id) AS totalCompleted
        FROM affiliate_courses c
        WHERE c.is_mandatory = true
    """, nativeQuery = true)
    List<Map<String, Object>> getMandatoryCourseProgress();


    // 2. CẢNH BÁO USER: Tìm những người thi trượt (is_passed = false) quá số lần cho phép
    @Query(value = """
        SELECT 
            u.id AS userId, 
            u.email AS email, 
            COUNT(qa.id) AS failedAttempts
        FROM users u
        JOIN affiliate_quiz_attempts qa ON u.id = qa.user_id
        WHERE qa.is_passed = false AND u.status = 'ACTIVE'
        GROUP BY u.id, u.email
        HAVING COUNT(qa.id) >= 3 -- Cảnh báo nếu rớt từ 3 lần trở lên
    """, nativeQuery = true)
    List<Map<String, Object>> getUsersWithHighFailureRate();


    // 3. THỜI GIAN HỌC: Top 10 User chăm chỉ nhất (Dựa vào accumulated_seconds)
    @Query(value = """
        SELECT 
            u.email AS email, 
            SUM(cp.accumulated_seconds) AS totalStudySeconds
        FROM users u
        JOIN affiliate_course_progress cp ON u.id = cp.user_id
        WHERE u.status = 'ACTIVE'
        GROUP BY u.id, u.email
        ORDER BY totalStudySeconds DESC
        LIMIT 10
    """, nativeQuery = true)
    List<Map<String, Object>> getTopHardworkingUsers();
}