package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "crm_role_automation_rules")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrmRoleAutomationRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rule_name", nullable = false)
    private String ruleName;

    @Column(name = "condition_type", nullable = false)
    private String conditionType; // VD: "EMAIL_DOMAIN"

    @Column(name = "condition_value", nullable = false)
    private String conditionValue; // VD: "@goalin.edu.vn"

    @Column(name = "assign_role_name", nullable = false)
    private String assignRoleName; // VD: "OFFICE_STAFF"

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}