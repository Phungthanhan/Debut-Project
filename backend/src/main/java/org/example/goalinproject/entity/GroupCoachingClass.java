package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "group_coaching_classes")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupCoachingClass {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name; // Tên lớp do AI hoặc Admin đặt

    @Column(name = "service_id")
    private Long serviceId;

    @Column(name = "mentor_id")
    private Long mentorId;

    private String topic;

    @Column(name = "selected_slot")
    private String selectedSlot;

    @Column(name = "student_count")
    private int studentCount;

    private String status; // PLANNING, CONFIRMED...

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
