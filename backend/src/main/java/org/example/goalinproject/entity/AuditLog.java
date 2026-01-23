package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

// 🔥 1. UNCOMMENT (BỎ GHI CHÚ) 2 DÒNG IMPORT NÀY
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs", schema = "public")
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

    // 🔥 THÊM MỚI: Mapping quan hệ để lấy Email user
    // insertable/updatable = false để không xung đột với cột actorUserId ở trên
    @ManyToOne(fetch = FetchType.EAGER) // Dùng Eager để lấy luôn thông tin User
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
