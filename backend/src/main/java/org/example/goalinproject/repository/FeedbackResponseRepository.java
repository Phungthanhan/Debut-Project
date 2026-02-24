package org.example.goalinproject.repository;

import org.example.goalinproject.entity.FeedbackResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackResponseRepository extends JpaRepository<FeedbackResponse, Long> {
    List<FeedbackResponse> findByClassId(Long classId);
    List<FeedbackResponse> findByInstructorId(Long instructorId);
    Optional<FeedbackResponse> findByStudentIdAndClassId(Long studentId, Long classId);
}
