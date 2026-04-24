package org.example.goalinproject.repository;

import org.example.goalinproject.entity.UserLearningPath;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserLearningPathRepository extends JpaRepository<UserLearningPath, Long> {
    List<UserLearningPath> findByUserId(Long userId);

    // Tìm một lộ trình cụ thể của một nhân sự (Dùng khi cập nhật tiến độ hoặc gia hạn)
    Optional<UserLearningPath> findByUserIdAndPathId(Long userId, Long pathId);

    // Kiểm tra nhân sự đã được gán lộ trình này chưa
    boolean existsByUserIdAndPathId(Long userId, Long pathId);

    // Xóa lộ trình cụ thể khỏi nhân sự
    void deleteByUserIdAndPathId(Long userId, Long pathId);

    // Thêm hàm này vào UserLearningPathRepository của bạn
    List<UserLearningPath> findByUserIdIn(List<Long> userIds);

    // Lấy danh sách ID lộ trình của một user (Dùng cho logic Filter hoặc hiển thị)
    @Query("SELECT u.pathId FROM UserLearningPath u WHERE u.userId = :userId")
    List<Long> findPathIdsByUserId(Long userId);
    // Sửa hàm lấy các lộ trình chưa hoàn thành (đang học hoặc chưa học)
    List<UserLearningPath> findByUserIdAndStatusNot(Long userId, String status);

    // Xóa toàn bộ liên kết khi Admin xóa lộ trình
    void deleteAllByPathId(Long pathId);

    // Đếm số lượng nhân sự (unique) đang học ít nhất 1 lộ trình
    @Query("SELECT COUNT(DISTINCT u.userId) FROM UserLearningPath u")
    long countDistinctUsersWithPaths();

    @Query("SELECT COUNT(DISTINCT u.userId) FROM UserLearningPath u WHERE u.deadlineAt < :time AND u.status != 'COMPLETED'")
    long countOverdueLearners(@Param("time") LocalDateTime time);
}
