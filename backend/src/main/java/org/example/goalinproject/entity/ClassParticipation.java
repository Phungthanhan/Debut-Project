package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "class_participations") // Bảng 16 trong ERD
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClassParticipation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id")
    private ClassEntity teachingClass;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private StudentProfiles student;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ParticipationStatus status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;


    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}