package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.class_preparation.enums.LeadStatus;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "class_participations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class ClassParticipation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- NO RELATIONSHIP FIELDS ---
    @Column(name = "class_id", nullable = false)
    private Long classId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    // --- STATUS & INFO ---
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ParticipationStatus status;

    @Column(name = "lead_status")
    @Enumerated(EnumType.STRING)
    private LeadStatus leadStatus;

    @Column(name = "registration_data", columnDefinition = "jsonb")
    private String registrationData;

    @Column(name = "change_count")
    @Builder.Default
    private Integer changeCount = 0;

    // --- AUDIT ---
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Thêm cột này vào ClassParticipation entity
    @Column(name = "reschedule_count", nullable = false)
    @Builder.Default // Nếu bạn dùng Lombok @Builder
    private Integer rescheduleCount = 0;

    @Column(name = "original_price")
    private BigDecimal originalPrice;

    @Column(name = "resolution_note", columnDefinition = "text")
    private String resolutionNote;

}
