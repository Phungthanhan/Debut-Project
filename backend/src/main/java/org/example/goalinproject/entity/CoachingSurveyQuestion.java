package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "coaching_survey_questions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoachingSurveyQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "survey_id", nullable = false)
    private Long surveyId;

    @Column(name = "question_text", columnDefinition = "TEXT", nullable = false)
    private String questionText;

    @Column(name = "question_type", nullable = false)
    private String questionType;

    @Column(name = "options_json", columnDefinition = "JSONB")
    private String optionsJson;

    @Column(name = "order_index")
    private Integer orderIndex;
}
