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

    // 🌟 ĐÃ BỎ `nullable = false` ĐỂ CÂU HỎI CÓ THỂ NẰM TRONG KHO CHUNG
    @Column(name = "quiz_id")
    private Long quizId;

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "question_type", nullable = false, length = 50)
    private String questionType;

    // 🌟 MỚI THÊM: Lưu độ khó của câu hỏi (EASY, MEDIUM, HARD)
    @Column(name = "level", length = 50)
    private String level;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;

    @Column(name = "category_id")
    private Long categoryId;
}