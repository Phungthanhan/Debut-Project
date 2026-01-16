package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.enums.DiscQuestionStatus;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "disc_questions") // Hoặc "disc_questions" tùy tên bảng thật trong DB
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Link tới bài Test cha
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disc_test_id", nullable = false)
    private DiscTest discTest;

    private String content;

    // Code dùng để map khi import Excel (VD: Q01, Q02...)
    private String code;

    @Column(name = "order_index")
    private Integer orderIndex;

    @Enumerated(EnumType.STRING)
    private DiscQuestionStatus status;

    private Boolean required;

    @Column(name = "created_at", insertable = false, updatable = false) // DB tự sinh
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false) // DB tự sinh
    private LocalDateTime updatedAt;

    // Quan hệ 1-N để xóa câu hỏi thì xóa luôn options (Cascade)
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DiscOption> options = new ArrayList<>();
}