package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_learning_paths")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLearningPath {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "path_id", nullable = false)
    private Long pathId;

    @Column(length = 50)
    private String status; // IN_PROGRESS, COMPLETED

    private Integer progress;

    @Column(name = "assigned_at")
    private LocalDateTime assignedAt;

    @Column(name = "deadline_at")
    private LocalDateTime deadlineAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
