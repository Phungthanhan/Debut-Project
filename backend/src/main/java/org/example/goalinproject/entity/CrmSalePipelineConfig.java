package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "crm_sale_pipeline_configs",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_user_pipeline_config", columnNames = {"user_id", "pipeline_id"})
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmSalePipelineConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "pipeline_id", nullable = false)
    private Long pipelineId;

    // Sức chứa tối đa của Sale này TẠI LUỒNG NÀY
    @Column(name = "max_capacity", nullable = false)
    @Builder.Default
    private Integer maxCapacity = 20;

    // Trạng thái: Có đang nhận số tự động từ luồng này không?
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
