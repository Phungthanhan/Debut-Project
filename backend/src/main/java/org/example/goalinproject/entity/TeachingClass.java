package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "class") // Tên bảng trong DB là 'class'
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeachingClass {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "class_type_id")
    private ClassType classType;

    @ManyToOne
    @JoinColumn(name = "instructor_id")
    private InstructorProfile instructor;

    @ManyToOne
    @JoinColumn(name = "service_id")
    private ServiceEntity service; // Link tới bảng Service

    // Feedback form ID tạm thời để Long hoặc map Entity nếu có
    @Column(name = "feedback_form_id")
    private Long feedbackFormId;

    @Enumerated(EnumType.STRING)
    private ClassStatus status; // DRAFT, OPEN, CONFIRMED, CANCELLED, COMPLETED

    private BigDecimal price;
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String thumbnail;

    @Column(name = "target_student_count")
    private Integer targetStudentCount;

    // --- CÁC TRƯỜNG MỚI ĐỂ ỔN ĐỊNH HỆ THỐNG (Note lại) ---
    // Mặc dù ERD không ghi rõ, nhưng để hiện Link Meet cho học viên, ta cần chỗ lưu
    // Tạm thời tôi map vào description hoặc giả định có bảng schedule chi tiết.
    // Nhưng tốt nhất nên thêm field này vào DB nếu được.
    // Nếu không được sửa DB, ta sẽ dùng bảng Class_Schedule.

    @Column(name = "registration_deadline")
    private LocalDateTime registrationDeadline;

    @Column(name = "requires_payment_before_confirm")
    private Boolean requiresPaymentBeforeConfirm;

    private LocalDateTime confirmedAt;

    @Column(name = "confirmed_by")
    private Long confirmedBy; // User ID

    // 🔥 OPTIMISTIC LOCKING (Bổ sung để hệ thống ổn định)
    @Version
    private Long version;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum ClassStatus { DRAFT, OPEN, CONFIRMED, CANCELLED, COMPLETED }

    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}