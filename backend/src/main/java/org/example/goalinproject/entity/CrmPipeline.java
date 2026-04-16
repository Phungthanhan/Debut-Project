package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "crm_pipelines")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmPipeline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", insertable = false)
    private LocalDateTime updatedAt;

    // 🌟 THÊM MỚI: Mã bảo mật riêng cho từng Luồng (Dùng cho Webhook)
    @Column(name = "webhook_token", unique = true)
    private String webhookToken;

    // 🌟 THÊM MỚI: Tự động sinh mã UUID ngẫu nhiên khi tạo mới Pipeline
    @PrePersist
    public void prePersist() {
        if (this.webhookToken == null) {
            this.webhookToken = UUID.randomUUID().toString().replace("-", "");
        }
    }
}