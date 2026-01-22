package org.example.goalinproject.entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode; // Nếu dùng Hibernate 6
import org.hibernate.annotations.UpdateTimestamp;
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

    @Column(name = "actor_user_id")
    private Long actorUserId;

    @Column(name = "entity_type")
    private String entityType;

    @Column(name = "entity_id")
    private Long entityId;

    @Column(name = "action")
    private String action;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "actor_user_id", insertable = false, updatable = false)
    private User actor;

    // 🔥 2. THÊM ANNOTATION @JdbcTypeCode(SqlTypes.JSON) VÀO ĐÂY
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "before_data", columnDefinition = "jsonb")
    private String beforeData;

    // 🔥 3. THÊM ANNOTATION @JdbcTypeCode(SqlTypes.JSON) VÀO ĐÂY
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "after_data", columnDefinition = "jsonb")
    private String afterData;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

