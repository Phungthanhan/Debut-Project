package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliatePathCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AffiliatePathCourseRepository extends JpaRepository<AffiliatePathCourse, Long> {
    // Lấy danh sách khóa học của 1 lộ trình (sắp xếp theo thứ tự order_index)
    List<AffiliatePathCourse> findByPathIdOrderByOrderIndexAsc(Long pathId);

    @Query("SELECT MAX(p.orderIndex) FROM AffiliatePathCourse p WHERE p.pathId = :pathId")
    Integer findMaxOrderIndexByPathId(Long pathId);

    List<AffiliatePathCourse> findByCourseId(Long courseId);
    // Xóa toàn bộ khóa học khỏi 1 lộ trình
    void deleteByPathId(Long pathId);

    // 🔥 THÊM ĐÚNG 1 DÒNG NÀY ĐỂ XÓA
    void deleteByPathIdAndCourseId(Long pathId, Long courseId);
}