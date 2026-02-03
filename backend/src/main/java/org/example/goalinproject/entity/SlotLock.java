package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.enrollment.enums.LockType;

import java.time.LocalDateTime;

@Entity
@Table(name = "slot_locks")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlotLock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "class_id")
    private ClassEntity teachingClass;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private StudentProfiles student;

    @Enumerated(EnumType.STRING)
    @Column(name = "lock_type")
    private LockType lockType; // REGISTER, CHANGE_CLASS

    @Column(name = "expired_at")
    private LocalDateTime expiredAt;

    private LocalDateTime createdAt;

    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}