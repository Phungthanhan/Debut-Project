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

    // Lấy câu hỏi cố định của một bài test
    List<AffiliateQuizQuestion> findByQuizId(Long quizId);

    // Lấy tất cả câu hỏi trong kho (khi không filter)
    List<AffiliateQuizQuestion> findByQuizIdIsNull();

    // Bốc ngẫu nhiên N câu hỏi bất kỳ TỪ KHO (quiz_id IS NULL)
    @Query(value = "SELECT * FROM affiliate_quiz_questions WHERE quiz_id IS NULL ORDER BY RANDOM() LIMIT :limit", nativeQuery = true)
    List<AffiliateQuizQuestion> findRandomQuestions(@Param("limit") int limit);

    // Dùng cho bộ lọc tìm kiếm ở giao diện Ngân hàng câu hỏi
    @Query("SELECT q FROM AffiliateQuizQuestion q WHERE q.quizId IS NULL " +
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

    @Query("SELECT COUNT(q) FROM AffiliateQuizQuestion q WHERE q.quizId IS NULL AND (:categoryId IS NULL OR q.categoryId = :categoryId)")
    long countBankQuestionsByCategory(@Param("categoryId") Long categoryId);

    boolean existsByContent(String content);

    boolean existsByContentAndIdNot(String content, Long id);
}