package org.example.goalinproject.repository;

import org.example.goalinproject.entity.FeedbackAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackAnswerRepository extends JpaRepository<FeedbackAnswer, Long> {
    List<FeedbackAnswer> findByFeedbackResponseId(Long feedbackResponseId);

    // Xóa tất cả câu trả lời (dùng khi cập nhật hoặc xóa feedback)
    @Modifying
    @Query("DELETE FROM FeedbackAnswer a WHERE a.feedbackResponseId = :responseId")
    void deleteByResponseId(@Param("responseId") Long responseId);
}
