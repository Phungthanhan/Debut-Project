package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "crm_activities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrmActivity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lead_id", nullable = false)
    private Long leadId;

    // Phân loại: NOTE (Ghi chú tay), CALL (Gọi điện), MEETING (Gặp), SYSTEM_LOG (Hệ thống tự ghi)
    @Column(name = "activity_type", nullable = false)
    private String activityType;

    // Ví dụ: SUCCESS (Bắt máy), FAILED (Không nghe máy), VOICEMAIL...
    @Column(name = "outcome")
    private String outcome;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    // 🌟 THÊM MỚI: Ghim ghi chú quan trọng lên đầu Timeline
    @Column(name = "is_pinned")
    @Builder.Default
    private Boolean isPinned = false;

    // 🌟 THÊM MỚI: Dùng để hệ thống lưu log ẩn (VD: Kéo thẻ từ A sang B, hoặc lưu link file ghi âm)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // 🌟 THÊM MỚI: Phục vụ tính năng sửa ghi chú
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}