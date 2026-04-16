package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "affiliate_quizzes")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AffiliateQuiz {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "pass_score", nullable = false)
    private Integer passScore;

    @Column(name = "time_limit_minutes")
    private Integer timeLimitMinutes;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;

    @Column(name = "total_questions")
    private Integer totalQuestions;

    @Column(name = "target_category_ids")
    private String targetCategoryIds;

    @Column(name = "target_levels")
    private String targetLevels;

    @Column(name = "target_question_types")
    private String targetQuestionTypes;

    // 🌟 ĐÃ THÊM: Lưu số lượng câu tự luận cần bốc (Hướng B)
    @Column(name = "target_essay_count")
    private Integer targetEssayCount;
}