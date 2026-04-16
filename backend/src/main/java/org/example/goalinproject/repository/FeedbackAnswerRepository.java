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

    // Tính điểm trung bình của toàn bộ Lớp học (targetId is null)
    @Query("SELECT COALESCE(AVG(a.rating), 0.0) FROM FeedbackAnswer a WHERE a.rating > 0 AND a.targetId IS NULL")
    Double getAverageClassRating();

    // Tính điểm trung bình của toàn bộ Mentor (targetId is not null)
    @Query("SELECT COALESCE(AVG(a.rating), 0.0) FROM FeedbackAnswer a WHERE a.rating > 0 AND a.targetId IS NOT NULL")
    Double getAverageMentorRating();
}
