package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "coaching_survey_tag_mappings")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoachingSurveyTagMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "survey_id", nullable = false)
    private Long surveyId;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "option_id", nullable = false)
    private String optionId;

    @Column(name = "tag_key", nullable = false)
    private String tagKey;
}
