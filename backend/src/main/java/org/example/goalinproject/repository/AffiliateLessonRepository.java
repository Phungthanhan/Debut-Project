package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateLesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface AffiliateLessonRepository extends JpaRepository<AffiliateLesson, Long> {

    // Lấy danh sách bài giảng theo Khóa học, sắp xếp theo thứ tự
    List<AffiliateLesson> findByCourseIdOrderByOrderIndexAsc(Long courseId);

    // Tìm thứ tự (order_index) lớn nhất hiện tại của một Khóa học
    @Query("SELECT COALESCE(MAX(l.orderIndex), -1) FROM AffiliateLesson l WHERE l.courseId = :courseId")
    Integer findMaxOrderIndexByCourseId(@Param("courseId") Long courseId);
    long countByCourseId(Long courseId);

    @Modifying
    @Transactional
    @Query("DELETE FROM AffiliateLesson l WHERE l.courseId = :courseId")
    void deleteByCourseId(@Param("courseId") Long courseId);
}
