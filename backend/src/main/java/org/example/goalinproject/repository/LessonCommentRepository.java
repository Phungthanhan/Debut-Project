package org.example.goalinproject.repository;

import org.example.goalinproject.entity.LessonComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonCommentRepository extends JpaRepository<LessonComment, Long> {
    // 🌟 CHO HỌC VIÊN: Chỉ lấy câu hỏi đã Public HOẶC câu hỏi do chính user này tạo (chờ duyệt)
    @Query("SELECT c FROM LessonComment c WHERE c.lessonId = :lessonId AND (c.isPublic = true OR c.user.id = :userId) ORDER BY c.createdAt ASC")
    List<LessonComment> findVisibleCommentsByLesson(@Param("lessonId") Long lessonId, @Param("userId") Long userId);

    
    // Lấy tất cả comment của 1 bài giảng, xếp theo thời gian cũ -> mới
    List<LessonComment> findByLessonIdOrderByCreatedAtAsc(Long lessonId);

    // Lấy danh sách câu hỏi gốc (không phải là câu trả lời) xếp mới nhất lên đầu
    List<LessonComment> findByParentIdIsNullOrderByCreatedAtDesc();


    // 🌟 CHO ADMIN: Lấy danh sách câu hỏi gốc, xếp cũ nhất lên đầu (Hỏi trước xếp trên)
    List<LessonComment> findByParentIdIsNullOrderByCreatedAtAsc();

    // Đếm xem câu hỏi này đã có câu trả lời nào chưa
    long countByParentId(Long parentId);

    // Lấy toàn bộ các câu trả lời của 1 câu hỏi gốc (Phục vụ hiển thị Thread Chat)
    List<LessonComment> findByParentIdOrderByCreatedAtAsc(Long parentId);

    // Xóa toàn bộ câu trả lời con khi câu hỏi gốc bị xóa (Tránh mồ côi dữ liệu)
    void deleteByParentId(Long parentId);
}