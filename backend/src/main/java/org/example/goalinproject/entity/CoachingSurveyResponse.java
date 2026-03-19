package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "coaching_survey_responses")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoachingSurveyResponse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "survey_id", nullable = false)
    private Long surveyId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "answers_json", columnDefinition = "JSONB", nullable = false)
    private String answersJson;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;
}
