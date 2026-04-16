package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "crm_marketing_interactions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmMarketingInteraction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lead_id")
    private Long leadId;

    @Column(name = "template_id")
    private Long templateId;

    @Column(name = "campaign_id")
    private Long campaignId;

    @Column(name = "node_id")
    private Long nodeId;

    @Column(name = "interaction_type", length = 50)
    private String interactionType;

    @Column(name = "tracking_data", columnDefinition = "TEXT")
    private String trackingData;

    @CreationTimestamp
    @Column(name = "interacted_at", updatable = false)
    private LocalDateTime interactedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "details", length = 500)
    private String details; // 🌟 Thêm trường này
}
