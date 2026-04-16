package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "instructor_availabilities") // Khớp tên bảng số nhiều
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstructorAvailability {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Ở đây mình để Long cho đơn giản, tránh Lazy load không cần thiết.
    @Column(name = "instructor_id")
    private Long instructorId;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "is_locked")
    private Boolean isLocked = false;

    @Column(name = "reason")
    private String reason;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isLocked == null) isLocked = false; // Mặc định là đăng ký rảnh
    }


}
