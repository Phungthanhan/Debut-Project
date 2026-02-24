package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.class_service_management.enums.EInvitationStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "substitute_invitations", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"request_id", "instructor_id"}) // Mapping Constraint Unique
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubstituteInvitation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id", nullable = false)
    private Long requestId;

    @Column(name = "instructor_id", nullable = false)
    private Long instructorId;

    @Enumerated(EnumType.STRING)
    private EInvitationStatus status;

    private LocalDateTime sentAt;
    private LocalDateTime respondedAt;

    @PrePersist
    protected void onCreate() {
        if (sentAt == null) sentAt = LocalDateTime.now();
        if (status == null) status = EInvitationStatus.WAITING;
    }
}