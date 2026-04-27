package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateQuizQuestion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AffiliateQuizQuestionRepository extends JpaRepository<AffiliateQuizQuestion, Long> {

    // 1. Lấy câu hỏi cố định của một bài test (Vẫn lấy cả câu đã xóa mềm để học viên xem lại bài)
    List<AffiliateQuizQuestion> findByQuizId(Long quizId);

    // 2. 🌟 ĐÃ SỬA: Lấy tất cả câu hỏi trong kho VÀ CHƯA BỊ XÓA (Dùng cho Export Excel)
    List<AffiliateQuizQuestion> findByQuizIdIsNullAndDeletedAtIsNull();

    // 3. 🌟 ĐÃ SỬA: Bốc ngẫu nhiên TỪ KHO các câu CHƯA BỊ XÓA
    @Query(value = "SELECT * FROM affiliate_quiz_questions WHERE quiz_id IS NULL AND deleted_at IS NULL ORDER BY RANDOM() LIMIT :limit", nativeQuery = true)
    List<AffiliateQuizQuestion> findRandomQuestions(@Param("limit") int limit);

    // 4. 🌟 ĐÃ SỬA: Bộ lọc tìm kiếm ở giao diện Ngân hàng (Thêm q.deletedAt IS NULL)
    @Query("SELECT q FROM AffiliateQuizQuestion q WHERE q.quizId IS NULL AND q.deletedAt IS NULL " +
            "AND (:level = '' OR q.level = :level) " +
            "AND (:questionType = '' OR q.questionType = :questionType) " +
            "AND (:categoryId = 0L OR q.categoryId = :categoryId OR (:categoryId = -1L AND q.categoryId IS NULL)) " +
            "AND (:keyword = '' OR LOWER(q.content) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<AffiliateQuizQuestion> findBankQuestions(
            @Param("level") String level,
            @Param("questionType") String questionType,
            @Param("categoryId") Long categoryId,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    // 5. 🌟 ĐÃ SỬA: Đếm số lượng câu hỏi trong danh mục (Thêm q.deletedAt IS NULL)
    @Query("SELECT COUNT(q) FROM AffiliateQuizQuestion q WHERE q.quizId IS NULL AND q.deletedAt IS NULL AND (:categoryId IS NULL OR q.categoryId = :categoryId)")
    long countBankQuestionsByCategory(@Param("categoryId") Long categoryId);

    // 6. 🌟 ĐÃ SỬA: Validate trùng nội dung (Bỏ qua các câu đã bị xóa)
    boolean existsByContentAndDeletedAtIsNull(String content);

    boolean existsByContentAndIdNotAndDeletedAtIsNull(String content, Long id);

    // ==========================================
    // 🌟 P4: TÍNH NĂNG THÙNG RÁC (TRASH)
    // ==========================================
    // Lấy các câu hỏi TRONG THÙNG RÁC (Đã bị xóa mềm -> deletedAt IS NOT NULL)
    @Query("SELECT q FROM AffiliateQuizQuestion q WHERE q.quizId IS NULL AND q.deletedAt IS NOT NULL " +
            "AND (:level = '' OR q.level = :level) " +
            "AND (:questionType = '' OR q.questionType = :questionType) " +
            "AND (:categoryId = 0L OR q.categoryId = :categoryId OR (:categoryId = -1L AND q.categoryId IS NULL)) " +
            "AND (:keyword = '' OR LOWER(q.content) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<AffiliateQuizQuestion> findTrashQuestions(
            @Param("level") String level,
            @Param("questionType") String questionType,
            @Param("categoryId") Long categoryId,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}