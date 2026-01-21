package org.example.goalinproject.entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode; // Nếu dùng Hibernate 6
import org.hibernate.type.SqlTypes;           // Nếu dùng Hibernate 6

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 1. Map quan hệ để lấy thông tin Admin từ ID
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_user_id", nullable = false)
    private User actor;

    @Column(name = "entity_type")
    private String entityType;

    @Column(name = "entity_id")
    private Long entityId;

    private String action;

    // 2. Map JSONB: Đọc về dạng String để dễ xử lý
    // Lưu ý: columnDefinition = "jsonb" giúp Hibernate hiểu đây là cột JSON
    @Column(name = "before_data", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON) // Dùng cái này nếu bạn chạy Spring Boot 3 / Hibernate 6
    private String beforeData;

    @Column(name = "after_data", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String afterData;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    private Long performedBy;

    private String performedByEmail;

    private String details;

}

