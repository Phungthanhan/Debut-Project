package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
<<<<<<< HEAD
import org.hibernate.annotations.CreationTimestamp;
=======

>>>>>>> 8b44d6e85f8ad5fdc2f365c75c02069259fda869
import java.time.LocalDateTime;

@Entity
@Table(name = "crm_activities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrmActivity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lead_id", nullable = false)
    private Long leadId;

    @Column(name = "activity_type", nullable = false, length = 50)
    private String activityType;

    @Column(name = "outcome", length = 50)
    private String outcome;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "created_by")
    private Long createdBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}