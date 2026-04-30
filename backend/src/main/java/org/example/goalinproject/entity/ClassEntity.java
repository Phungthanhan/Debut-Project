package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.workshop_management.controller.WorkshopRulesConverter;
import org.hibernate.annotations.Formula;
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

    @Column(name = "blueprint_id")
    private Long blueprintId;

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

    @Column(name = "schedule_pattern")
    private String schedulePattern; // VD: "Tối Thứ 2 (20:00)"

    @Column(name = "ai_matching_group_id")
    private String aiMatchingGroupId;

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

    @Column(name = "workshop_proposal_id")
    private Long workshopProposalId;

    @Column(name = "workshop_rules", columnDefinition = "TEXT")
    @Convert(converter = WorkshopRulesConverter.class)
    private WorkshopRules workshopRules;

    @Column(name = "create_by")
    private Long createBy;

    @Column(name = "operator_id")
    private Long operatorId;

    @Column(name = "owner_id")
    private Long ownerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "operator_status")
    private EOperatorStatus operatorStatus;

    @Column(name = "google_event_id")
    private String googleEventId;

    // 🔥 THÊM ĐOẠN NÀY VÀO 👇
    // Đây là câu lệnh SQL con (Sub-query) để đếm số học viên trong bảng class_participations
    // Nó sẽ tự động map vào biến currentStudents
    @Formula("(SELECT COUNT(*) FROM class_participations cp WHERE cp.class_id = id AND cp.status IN ('REGISTERED', 'STUDYING', 'COMPLETED', 'RATED'))")
    private Integer currentStudents;

    @Column(name = "cancel_reason", columnDefinition = "TEXT")
    private String cancelReason;
}