package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notification_template_configs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationTemplateConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_code", nullable = false, unique = true)
    private String typeCode;

    @Column(name = "type_name", nullable = false)
    private String typeName;

    @Column(name = "group_name", nullable = false)
    private String groupName;

    // 🔥 THÊM CỘT NÀY ĐỂ LỌC THEO PHÂN HỆ (LMS, CRM, COACHING...)
    @Column(name = "module_name")
    private String moduleName;

    @Column(name = "brevo_template_id", nullable = false)
    private Long brevoTemplateId;

    @Column(name = "allowed_shortcodes", columnDefinition = "text")
    private String allowedShortcodes;

    // 🔥 TRƯỜNG MỚI THÊM VÀO
    @Column(name = "is_custom", nullable = false)
    @Builder.Default
    private Boolean isCustom = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}