package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "crm_activities")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_id", nullable = false)
    private CrmLead lead;

    @Column(name = "activity_type", nullable = false, length = 50)
    private String activityType; // NOTE, SYSTEM_EMAIL, CALL_LOG, STAGE_CHANGE

    @Column(name = "outcome", length = 50)
    private String outcome;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;
}