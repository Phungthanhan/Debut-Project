package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.class_service_management.enums.ESubstituteStatus;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "substitute_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubstituteRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "class_id")
    private Long classId;

    @Column(name = "schedule_id")
    private Long scheduleId;

    @Column(name = "original_instructor_id")
    private Long originalInstructorId;

    @Column(name = "substitute_instructor_id")
    private Long substituteInstructorId;

    @Enumerated(EnumType.STRING)
    private ESubstituteStatus status;

    private Double bonusRate;

    @Column(columnDefinition = "TEXT")
    private String reason; // ✅ Mới thêm

    @Column(columnDefinition = "TEXT")
    private String adminNote;

    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (status == null) status = ESubstituteStatus.PENDING;
        if (bonusRate == null) bonusRate = 1.0;
    }
}