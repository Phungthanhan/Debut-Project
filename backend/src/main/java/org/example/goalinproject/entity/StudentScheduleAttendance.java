package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.enrollment.enums.CheckInMethod; // 🔥 Import Enum
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "student_schedule_attendances", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"schedule_id", "student_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentScheduleAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Giữ nguyên ID (không dùng Relation) theo yêu cầu
    @Column(name = "schedule_id", nullable = false)
    private Long scheduleId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "is_checked_in")
    private Boolean isCheckedIn;

    @Column(name = "check_in_time")
    private LocalDateTime checkInTime;

    // 🔥 SỬA: Dùng Enum thay vì String
    @Enumerated(EnumType.STRING)
    @Column(name = "check_in_method")
    private CheckInMethod checkInMethod;

    @Column(name = "note")
    private String note;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}