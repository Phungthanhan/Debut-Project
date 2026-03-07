package org.example.goalinproject.entity; // Điều chỉnh package

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.class_service_management.enums.WaitlistStatus;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "class_waitlists")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClassWaitlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "class_id", nullable = false)
    private Long classId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "invited_class_id")
    private Long invitedClassId; // Lớp thực tế được mời vào

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private WaitlistStatus status;

    @Column(name = "invited_at")
    private LocalDateTime invitedAt;

    @Column(name = "invite_expires_at")
    private LocalDateTime inviteExpiresAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Thiết lập default value trước khi lưu lần đầu
    @PrePersist
    public void prePersist() {
        if (this.status == null) {
            this.status = WaitlistStatus.WAITING;
        }
    }
}