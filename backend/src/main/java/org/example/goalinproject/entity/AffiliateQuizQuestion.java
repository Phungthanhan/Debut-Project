package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "affiliate_quiz_questions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AffiliateQuizQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "quiz_id", nullable = false)
    private Long quizId;

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "question_type", nullable = false, length = 50)
    private String questionType;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;
}
