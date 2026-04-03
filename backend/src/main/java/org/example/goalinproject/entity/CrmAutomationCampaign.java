package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.customer_relationship_management.enums.TriggerType;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "crm_automation_campaigns")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmAutomationCampaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "trigger_type", length = 50)
    private TriggerType triggerType;

    @Column(name = "trigger_condition", length = 255)
    private String triggerCondition;

    @Column(name = "entry_node_id")
    private Long entryNodeId;

    @Column(name = "exit_segment_id")
    private Long exitSegmentId;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}