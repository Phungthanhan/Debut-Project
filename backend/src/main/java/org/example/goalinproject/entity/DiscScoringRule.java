package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "disc_scoring_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscScoringRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disc_test_id", nullable = false)
    private DiscTest discTest;

    @Column(name = "name")
    private String name;

    @Column(name = "description")
    private String description;

    private Integer version;

    private String type;

    // Map cột JSONB sang Map Java
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "rule_config", columnDefinition = "jsonb")
    private Map<String, Object> ruleConfig;

    @Column(name = "is_active")
    private Boolean isActive;

    // Người tạo (Link tới bảng User)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", insertable = false, updatable = false) // DB tự sinh
    private LocalDateTime createdAt;
}
