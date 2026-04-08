package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.class_service_management.enums.ECoachingStatus;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "coaching_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class CoachingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "feedback_form_id")
    private Long feedbackFormId;

    @Column(name = "title", length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // --- FOREIGN KEYS (Dạng Long - No Relation Style) ---

    @Column(name = "student_id", nullable = false)
    private Long studentId; // Học viên

    @Column(name = "instructor_id", nullable = false)
    private Long instructorId; // Người hướng dẫn (Quan trọng để logic tìm tên GV hoạt động)

    @Column(name = "reference_disc_attempt_id")
    private Long referenceDiscAttemptId;

    @Column(name = "reference_holland_attempt_id")
    private Long referenceHollandAttemptId;

    // --- TIME & INFO ---

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "meeting_link", length = 255)
    private String meetingLink;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 255)
    private ECoachingStatus status; // VD: ACTIVE, COMPLETED, CANCELLED

    // --- PAYMENT & AUDIT ---

    @Column(name = "cost")
    @Builder.Default
    private Double cost = 0.0; // Dùng Double theo schema (hoặc BigDecimal nếu muốn chuẩn tiền tệ)

    @Column(name = "is_paid")
    @Builder.Default
    private Boolean isPaid = false;

    @Column(name = "cancel_reason", columnDefinition = "TEXT")
    private String cancelReason;

    @Column(name = "created_by")
    private Long createdBy; // Lưu User ID hoặc Email người tạo

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Entity: CoachingSession
    @Column(name = "operator_id")
    private Long operatorId; // Người phụ trách chính

    @Enumerated(EnumType.STRING)
    @Column(name = "operator_status")
    private EOperatorStatus operatorStatus;

    // Thêm trường này vào file Entity CoachingSession.java
    @Column(name = "google_event_id")
    private String googleEventId;

    //them
    @Column(name = "is_cohost_granted")
    private Boolean isCohostGranted;

    @Column(name = "class_type_id")
    private Long classTypeId;
}
