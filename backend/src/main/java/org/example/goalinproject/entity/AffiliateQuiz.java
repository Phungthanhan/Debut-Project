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
    private String targetCategoryIds; // Lưu dưới dạng chuỗi "1,2,3"

    @Column(name = "target_levels")
    private String targetLevels; // Lưu dưới dạng chuỗi "EASY,MEDIUM"
}
