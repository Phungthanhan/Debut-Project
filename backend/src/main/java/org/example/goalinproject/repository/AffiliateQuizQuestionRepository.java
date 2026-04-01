package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateQuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AffiliateQuizQuestionRepository extends JpaRepository<AffiliateQuizQuestion, Long> {

    // Lấy câu hỏi cố định của một bài test
    List<AffiliateQuizQuestion> findByQuizId(Long quizId);

    // Lấy tất cả câu hỏi trong kho (khi không filter)
    List<AffiliateQuizQuestion> findByQuizIdIsNull();

    // Lấy câu hỏi trong kho + có lọc theo độ khó
    List<AffiliateQuizQuestion> findByQuizIdIsNullAndLevel(String level);

    // Bốc ngẫu nhiên N câu hỏi bất kỳ TỪ KHO (quiz_id IS NULL)
    @Query(value = "SELECT * FROM affiliate_quiz_questions WHERE quiz_id IS NULL ORDER BY RANDOM() LIMIT :limit", nativeQuery = true)
    List<AffiliateQuizQuestion> findRandomQuestions(@Param("limit") int limit);

    // 🌟 ĐÃ SỬA: Đổi category thành category_id và ép kiểu Long
    // Bốc ngẫu nhiên N câu hỏi theo CHỦ ĐỀ TỪ KHO
    @Query(value = "SELECT * FROM affiliate_quiz_questions WHERE category_id = :categoryId AND quiz_id IS NULL ORDER BY RANDOM() LIMIT :limit", nativeQuery = true)
    List<AffiliateQuizQuestion> findRandomQuestionsByCategory(@Param("categoryId") Long categoryId, @Param("limit") int limit);

    // Dùng cho bộ lọc tìm kiếm ở giao diện Ngân hàng câu hỏi
    // 🌟 ĐÃ SỬA: Không dùng IS NULL nữa để chiều lòng PostgreSQL
    @Query("SELECT q FROM AffiliateQuizQuestion q WHERE q.quizId IS NULL " +
            "AND (:level = '' OR q.level = :level) " +
            "AND (:categoryId = 0 OR q.categoryId = :categoryId)")
    List<AffiliateQuizQuestion> findBankQuestions(
            @Param("level") String level,
            @Param("categoryId") Long categoryId
    );




}