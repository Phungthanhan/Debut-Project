package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "crm_stages")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmStage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pipeline_id", nullable = false)
    private Long pipelineId;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "order_index")
    @Builder.Default
    private Integer orderIndex = 0;

    @Column(name = "color", length = 20)
    private String color;

    @Column(name = "is_system_stage")
    @Builder.Default
    private Boolean isSystemStage = false;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;

    // Tỉ lệ chốt đơn của bước này (0 - 100%)
    @Column(name = "probability")
    private Integer probability;

    @UpdateTimestamp
    @Column(name = "updated_at", insertable = false)
    private LocalDateTime updatedAt;

    @Column(name = "is_won_stage")
    private Boolean isWonStage = false;

    @Column(name = "is_lost_stage")
    private Boolean isLostStage = false;
    public Boolean getIsWonStage() {
        return isWonStage != null ? isWonStage : false;
    }

    public Boolean getIsLostStage() {
        return isLostStage != null ? isLostStage : false;
    }
}
