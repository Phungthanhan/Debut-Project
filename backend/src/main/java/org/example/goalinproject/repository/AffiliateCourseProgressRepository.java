package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateCourseProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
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
}
