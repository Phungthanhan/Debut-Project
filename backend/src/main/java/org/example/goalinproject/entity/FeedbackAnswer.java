package org.example.goalinproject.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "feedback_answers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "feedback_response_id")
    private Long feedbackResponseId;

    @Column(name = "question_id")
    private Long questionId;

    @Column(name = "answer_value")
    private String answerValue;

    @Column(name = "note")
    private String note;

    @Column(name = "rating")
    private Double rating;

    @Column(name = "target_id")
    private Long targetId; // Lưu ID của Mentor bị đánh giá
}
