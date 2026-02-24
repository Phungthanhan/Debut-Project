package org.example.goalinproject.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "feedback_form_questions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackFormQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "feedback_form_id")
    private Long feedbackFormId;

    @Column(name = "content")
    private String content;

    @Column(name = "question_type")
    private String questionType;

    @Column(name = "order_index")
    private Integer orderIndex;

    @Column(name = "options", columnDefinition = "text")
    private String options;

    @Column(name = "obligatory")
    private Boolean isRequired = false;
}
