package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "survey_tag_rules")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyTagRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "survey_id", nullable = false)
    private Long surveyId;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "option_id", nullable = false)
    private String optionId;

    @Column(name = "assign_tag_id", nullable = false)
    private Long assignTagId;
}
