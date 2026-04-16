package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.enrollment.enums.RequestStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "consultation_requests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "phone_number")
    private String phoneNumber;

    private String email;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "preferred_time")
    private String preferredTime;

    @ManyToOne
    @JoinColumn(name = "service_id")
    private ServiceEntity service; // Gói dịch vụ quan tâm

    @ManyToOne
    @JoinColumn(name = "student_id")
    private StudentProfiles student; // Nếu đã đăng nhập

    @Enumerated(EnumType.STRING)
    private RequestStatus status; // PENDING, PROCESSED, CANCELLED

    private String adminNote;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); status = RequestStatus.PENDING; }
}