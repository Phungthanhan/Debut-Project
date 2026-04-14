package org.example.goalinproject.repository;

import org.example.goalinproject.entity.LessonComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonCommentRepository extends JpaRepository<LessonComment, Long> {
    // Lấy tất cả comment của 1 bài giảng, xếp theo thời gian cũ -> mới
    List<LessonComment> findByLessonIdOrderByCreatedAtAsc(Long lessonId);

    // Lấy danh sách câu hỏi gốc (không phải là câu trả lời) xếp mới nhất lên đầu
    List<LessonComment> findByParentIdIsNullOrderByCreatedAtDesc();

    // Đếm xem câu hỏi này đã có câu trả lời nào chưa
    long countByParentId(Long parentId);
}