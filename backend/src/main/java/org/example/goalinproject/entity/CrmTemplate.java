package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "crm_templates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrmTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "provider_template_id", length = 255)
    private String providerTemplateId;

    @Column(nullable = false, length = 255)
    private String name; // Tên mẫu trên Brevo

    @Column(length = 50, nullable = false)
    @Builder.Default
    private String channel = "EMAIL";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "required_variables", columnDefinition = "jsonb")
    private List<String> requiredVariables;

    @Column(length = 255)
    private String subject; // Tiêu đề email trên Brevo

    @Column(nullable = false, length = 50)
    private String type;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @UpdateTimestamp
    @Column(name = "last_synced_at")
    private LocalDateTime lastSyncedAt; // Thời gian đồng bộ gần nhất

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}