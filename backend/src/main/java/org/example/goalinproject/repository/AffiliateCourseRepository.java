package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AffiliateCourseRepository extends JpaRepository<AffiliateCourse, Long> {
    boolean existsByTitleIgnoreCase(String title);
    // Lấy danh sách khóa học và sắp xếp theo lộ trình (orderIndex)
    List<AffiliateCourse> findAllByOrderByOrderIndexAsc();
    // 🔥 Hàm lấy orderIndex cao nhất hiện tại
    @Query("SELECT MAX(c.orderIndex) FROM AffiliateCourse c")
    Integer findMaxOrderIndex();
    long countByStatus(String status);
}
