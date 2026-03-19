package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "crm_workflows")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrmWorkflow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rule_name", nullable = false)
    private String ruleName;

    @Column(name = "trigger_type", nullable = false)
    private String triggerType;

    @Column(name = "trigger_condition", nullable = false)
    private String triggerCondition;

    @Column(name = "action_type", nullable = false)
    private String actionType;

    @Column(name = "action_template_id")
    private Long actionTemplateId;

    @Column(name = "delay_minutes")
    private Integer delayMinutes;

    @Column(name = "is_active")
    private Boolean isActive;
}