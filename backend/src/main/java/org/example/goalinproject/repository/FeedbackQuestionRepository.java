package org.example.goalinproject.repository;

import org.example.goalinproject.entity.FeedbackFormQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackQuestionRepository extends JpaRepository<FeedbackFormQuestion, Long> {
    List<FeedbackFormQuestion> findByFeedbackFormIdOrderByOrderIndexAsc(Long feedbackFormId);
}
