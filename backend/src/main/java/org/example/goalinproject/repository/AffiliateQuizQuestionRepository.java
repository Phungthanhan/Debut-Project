package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateQuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AffiliateQuizQuestionRepository extends JpaRepository<AffiliateQuizQuestion, Long> {

    // Hàm cũ của team (giữ nguyên)
    List<AffiliateQuizQuestion> findByQuizId(Long quizId);

    // 🌟 SỬA Ở ĐÂY: Xóa @Query cũ đi và thay bằng 2 hàm tự động này
    // Hàm 1: Lấy tất cả câu hỏi trong kho (khi không filter)
    List<AffiliateQuizQuestion> findByQuizIdIsNull();

    // Hàm 2: Lấy câu hỏi trong kho + có lọc theo độ khó
    List<AffiliateQuizQuestion> findByQuizIdIsNullAndLevel(String level);

    // Bốc ngẫu nhiên N câu hỏi bất kỳ từ kho
    @Query(value = "SELECT * FROM affiliate_quiz_questions ORDER BY RANDOM() LIMIT :limit", nativeQuery = true)
    List<AffiliateQuizQuestion> findRandomQuestions(@Param("limit") int limit);

    // Bốc ngẫu nhiên N câu hỏi theo CHỦ ĐỀ (Category)
    @Query(value = "SELECT * FROM affiliate_quiz_questions WHERE category = :category ORDER BY RANDOM() LIMIT :limit", nativeQuery = true)
    List<AffiliateQuizQuestion> findRandomQuestionsByCategory(@Param("category") String category, @Param("limit") int limit);

    

}