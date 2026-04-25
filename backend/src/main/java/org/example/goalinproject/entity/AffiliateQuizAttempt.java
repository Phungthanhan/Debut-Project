package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "affiliate_quiz_attempts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AffiliateQuizAttempt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "quiz_id", nullable = false)
    private Long quizId;

    @Column(name = "score", nullable = false, precision = 5, scale = 2)
    private BigDecimal score;

    @Column(name = "is_passed")
    @Builder.Default
    private Boolean isPassed = false;

    // 🌟 ĐÃ THÊM: Trạng thái (COMPLETED hoặc PENDING)
    @Column(name = "status", length = 50)
    @Builder.Default
    private String status = "COMPLETED";

    // 🌟 ĐÃ THÊM: Điểm trắc nghiệm tự động chấm
    @Column(name = "objective_score", precision = 5, scale = 2)
    private BigDecimal objectiveScore;

    // 🌟 ĐÃ THÊM: Điểm tự luận do chuyên gia chấm
    @Column(name = "essay_score", precision = 5, scale = 2)
    private BigDecimal essayScore;

    // 🌟 ĐÃ THÊM: Lời nhận xét của chuyên gia
    @Column(name = "feedback", columnDefinition = "text")
    private String feedback;

    @Column(name = "attempted_at", updatable = false)
    private LocalDateTime attemptedAt;

    // 🌟 HAI TRƯỜNG MỚI ĐỂ LÀM TÍNH NĂNG REVIEW & PRACTICE
    @Column(name = "is_practice")
    private Boolean isPractice;

    @Column(name = "user_answers_json", columnDefinition = "text")
    private String userAnswersJson;

    @PrePersist
    protected void onCreate() {
        attemptedAt = LocalDateTime.now();
    }


}