package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.enrollment.enums.EClassType;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "feedback_forms")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackForm {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code")
    private String code;

    @Column(name = "name")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "applies_to")
    private EClassType appliesTo;

    private Integer version;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "is_evaluate_instructor")
    private Boolean isEvaluateInstructor;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
