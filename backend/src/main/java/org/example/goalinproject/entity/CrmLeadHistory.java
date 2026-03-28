package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "crm_lead_histories")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmLeadHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lead_id", nullable = false)
    private Long leadId;

    @Column(name = "old_stage_id")
    private Long oldStageId;

    @Column(name = "new_stage_id")
    private Long newStageId;

    @Column(name = "changed_by")
    private Long changedBy;

    @Column(name = "note", columnDefinition = "text")
    private String note;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;
}
