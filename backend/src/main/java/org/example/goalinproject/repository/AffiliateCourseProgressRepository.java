package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateCourse;
import org.example.goalinproject.entity.AffiliateCourseProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AffiliateCourseProgressRepository extends JpaRepository<AffiliateCourseProgress, Long> {
    // Lấy các bài đã hoàn thành của một user
    List<AffiliateCourseProgress> findByUserIdAndStatus(Long userId, String status);

    // Lấy tiến độ của 1 danh sách bài giảng (Dùng cho API 3.7)
    List<AffiliateCourseProgress> findByUserIdAndLessonIdIn(Long userId, List<Long> lessonIds);

    // Lấy tiến độ của 1 bài giảng cụ thể (Dùng cho API 3.8)
    Optional<AffiliateCourseProgress> findByUserIdAndLessonId(Long userId, Long lessonId);

    // Đếm số bài học đã hoàn thành trong 1 danh sách bài học cụ thể
    long countByUserIdAndLessonIdInAndStatus(Long userId, List<Long> lessonIds, String status);

    // Lấy tổng số bài giảng và số bài giảng đã hoàn thành của 1 user (Cho Dashboard)
    @org.springframework.data.jpa.repository.Query(value =
            "SELECT " +
                    "  (SELECT COUNT(l.id) FROM affiliate_lessons l) AS total_lessons, " +
                    "  (SELECT COUNT(p.id) FROM affiliate_course_progress p WHERE p.user_id = :userId AND p.status = 'COMPLETED') AS completed_lessons",
            nativeQuery = true)
    java.util.Map<String, Long> getLearningProgressStats(@org.springframework.data.repository.query.Param("userId") Long userId);

    // Xóa tất cả tiến độ liên quan đến 1 bài giảng
    void deleteAllByLessonId(Long lessonId);

    // 🔥 Đếm số bài học đã hoàn thành (status = 'COMPLETED') thuộc về 1 khóa học cụ thể
    @Query("SELECT COUNT(p) FROM AffiliateCourseProgress p JOIN AffiliateLesson l ON p.lessonId = l.id " +
            "WHERE p.userId = :userId AND l.courseId = :courseId AND p.status = 'COMPLETED'")
    long countCompletedLessonsByCourse(@Param("userId") Long userId, @Param("courseId") Long courseId);

    // Kiểm tra xem đã bắt đầu học bài nào chưa (để hiện status IN_PROGRESS)
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END " +
            "FROM AffiliateCourseProgress p JOIN AffiliateLesson l ON p.lessonId = l.id " +
            "WHERE p.userId = :userId AND l.courseId = :courseId")
    boolean hasStartedCourse(@Param("userId") Long userId, @Param("courseId") Long courseId);

    // Dùng để đếm xem có bao nhiêu tiến độ học liên quan đến danh sách bài giảng
    long countByLessonIdIn(List<Long> lessonIds);


    // Thêm hàm này vào AffiliateCourseProgressRepository.java
    AffiliateCourseProgress findFirstByUserIdAndCourseIdAndLessonIdIsNull(Long userId, Long courseId);

    List<AffiliateCourseProgress> findByUserIdInAndStatus(Collection<Long> userIds, String status);
}
