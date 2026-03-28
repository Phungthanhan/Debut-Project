package org.example.goalinproject.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "crm_sale_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmSaleProfile {
    @Id
    private Long userId;
    @Column(name = "is_auto_receive")
    private Boolean isAutoReceive = true;
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    // Số lượng Lead tối đa Sale có thể chăm sóc cùng lúc
    @Column(name = "max_leads_capacity")
    private Integer maxLeadsCapacity;

    // Số lượng Lead hiện tại đang cầm
    @Column(name = "current_leads_count")
    private Integer currentLeadsCount;

    // Thời điểm hệ thống tự động chia Lead lần gần nhất
    @Column(name = "last_assigned_at")
    private LocalDateTime lastAssignedAt;

    // Thêm đoạn này vào CrmSaleProfile.java
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "crm_sale_allowed_pipelines", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "pipeline_id")
    private Set<Long> allowedPipelineIds = new HashSet<>();
}
