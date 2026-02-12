package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.enrollment.enums.CheckInMethod;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "student_schedule_attendances",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"schedule_id", "student_id"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class StudentScheduleAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- Foreign Keys (No-Relation Style) ---
    @Column(name = "schedule_id", nullable = false)
    private Long scheduleId; // FK -> class_schedule.id

    @Column(name = "student_id", nullable = false)
    private Long studentId; // FK -> student_profile.id (hoặc users.id tùy mapping của bạn)

    // --- Thông tin điểm danh ---

    // --- Thông tin điểm danh ---
    @Column(name = "is_checked_in")
    @Builder.Default
    private Boolean isCheckedIn = false;

    @Column(name = "check_in_time")
    private LocalDateTime checkInTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "check_in_method")
    private CheckInMethod checkInMethod;

    @Column(name = "note")
    private String note;

    // --- Audit ---
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
