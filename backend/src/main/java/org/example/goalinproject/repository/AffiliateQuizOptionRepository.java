package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateQuizOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface AffiliateQuizOptionRepository extends JpaRepository<AffiliateQuizOption, Long> {

    // Lấy tất cả đáp án của một danh sách câu hỏi (để tối ưu truy vấn N+1)
    List<AffiliateQuizOption> findByQuestionIdIn(List<Long> questionIds);

    // Tìm tất cả các đáp án ĐÚNG của một danh sách câu hỏi
    List<AffiliateQuizOption> findByQuestionIdInAndIsCorrectTrue(List<Long> questionIds);

    @Modifying
    @Transactional
    @Query("DELETE FROM AffiliateQuizOption o WHERE o.questionId IN :questionIds")
    void deleteAllByQuestionIdIn(List<Long> questionIds);

    // Xóa toàn bộ đáp án của 1 câu hỏi
    void deleteByQuestionId(Long questionId);

    // 🌟 ĐÃ BỔ SUNG: Dùng cho thuật toán startQuiz (Trộn đề) để lấy các đáp án của 1 câu hỏi cụ thể
    List<AffiliateQuizOption> findByQuestionId(Long questionId);

}