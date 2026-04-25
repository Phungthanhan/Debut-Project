package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "lesson_comments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LessonComment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long lessonId; // ID bài giảng từ file LessonPlayer của bạn

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user; // Người đặt câu hỏi

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "parent_id")
    private Long parentId; // Nếu null là câu hỏi gốc, nếu có ID là câu trả lời cho câu hỏi đó

    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "is_public")
    @Builder.Default
    private Boolean isPublic = false;

    @Column(name = "locked_by_user_id")
    private Long lockedByUserId; // Lưu ID của Admin đang xử lý

    @Column(name = "locked_at")
    private LocalDateTime lockedAt; // Lưu thời gian bắt đầu khóa (để đếm ngược 30 phút)
}