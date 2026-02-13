package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.workshop_management.controller.WorkshopRulesConverter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "classes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ClassEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- REFACTOR: DÙNG ID ---
    @Column(name = "class_type_id")
    private Long classTypeId;

    @Column(name = "instructor_id")
    private Long instructorId;

    @Column(name = "service_id")
    private Long serviceId;

    @Column(name = "feedback_form_id")
    private Long feedbackFormId;

    // --- INFO ---
    @Enumerated(EnumType.STRING)
    private ClassStatus status;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "title")
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String thumbnail;

    @Column(name = "target_student_count")
    private Integer targetStudentCount;

    @Column(name = "registration_deadline")
    private LocalDateTime registrationDeadline;

    @Column(name = "requires_payment_before_confirm")
    private Boolean requiresPaymentBeforeConfirm;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @Column(name = "confirmed_by")
    private Long confirmedBy;

    // --- OPTIMISTIC LOCKING ---
    @Version
    private Long version;

    // --- AUDIT ---
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @Column(name = "workshop_proposal_id")
    private Long workshopProposalId;

    @Column(name = "workshop_rules", columnDefinition = "TEXT")
    @Convert(converter = WorkshopRulesConverter.class)
    private WorkshopRules workshopRules;
}