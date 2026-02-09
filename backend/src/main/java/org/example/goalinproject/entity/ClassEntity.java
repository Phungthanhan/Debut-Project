package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "classes")
@Data // Tự sinh Getter/Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class) // Tự động cập nhật created_at/updated_at
public class ClassEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- REFACTOR: DÙNG ID THAY VÌ OBJECT ---

    @Column(name = "class_type_id")
    private Long classTypeId; // Thay cho ClassType classType

    @Column(name = "instructor_id")
    private Long instructorId; // Thay cho InstructorProfile instructor

    @Column(name = "service_id")
    private Long serviceId; // Thay cho ServiceEntity service

    // ----------------------------------------

    @Column(name = "feedback_form_id")
    private Long feedbackFormId;

    @Enumerated(EnumType.STRING)
    private ClassStatus status; // OPEN, CONFIRMED, CANCELLED...

    private BigDecimal price;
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
    private Long confirmedBy; // User ID

    // 🔥 OPTIMISTIC LOCKING
    @Version
    private Long version;

    // --- AUDITING ---
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}