package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "disc_options") // Hoặc "disc_options"
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscOption {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Link tới câu hỏi cha
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private DiscQuestion question;

    private String content;

    // Lưu D, I, S, C (Dùng String hoặc Enum đều được, ở đây dùng String cho linh hoạt)
    @Column(name = "disc_factor", length = 1)
    private String discFactor;

    private Integer weight;

    // Soft delete để tránh mất lịch sử làm bài cũ
    @Column(name = "is_deleted")
    @Builder.Default
    private Boolean isDeleted = false;
}
