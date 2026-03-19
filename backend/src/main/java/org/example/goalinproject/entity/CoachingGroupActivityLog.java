package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.coaching_group.enums.CoachingGroupActivityAction;

import java.time.LocalDateTime;

@Entity
@Table(name = "coaching_group_activity_logs")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CoachingGroupActivityLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "class_id", nullable = false)
    private Long classId;

    @Column(name = "user_id") // ID của nhân viên thao tác
    private Long userId;

    @Column(name = "user_name") // Lưu luôn tên cho nhẹ DB lúc query
    private String userName;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false)
    private CoachingGroupActivityAction action;

    @Column(name = "details", columnDefinition = "TEXT") // VD: "Đổi Mentor từ A sang B"
    private String details;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }
}