package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.coaching_group.enums.JourneyStatus;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "student_journeys")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class StudentJourney {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "pathway_id")
    private Long pathwayId;

    @Column(name = "total_purchased_sessions", nullable = false)
    @Builder.Default
    private Integer totalPurchasedSessions = 1;

    @Column(name = "current_session_index", nullable = false)
    @Builder.Default
    private Integer currentSessionIndex = 1;

    // Lưu dữ liệu JSONB dưới dạng String
    @Column(name = "pathway_snapshot", columnDefinition = "jsonb", nullable = false)
    private String pathwaySnapshot;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    @Builder.Default
    private JourneyStatus status = JourneyStatus.IN_PROGRESS;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}