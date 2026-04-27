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

    @Column(name = "quiz_id")
    private Long quizId;

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "question_type", nullable = false, length = 50)
    private String questionType;

    @Column(name = "level", length = 50)
    private String level;

    @Column(name = "explanation", columnDefinition = "text")
    private String explanation;

    // 🌟 ĐÃ THÊM: Chế độ chấm (AUTO_PASS hoặc MANUAL)
    @Column(name = "grading_mode", length = 50)
    private String gradingMode;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "is_from_bank")
    private Boolean isFromBank;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}