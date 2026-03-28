package org.example.goalinproject.entity;

import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "crm_sales_kpis")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrmSalesKpi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sales_id")
    private Long salesId;

    // XÓA trường targetMonth cũ đi, thay bằng 2 trường này:

    @Column(name = "period_type", nullable = false, length = 20)
    private String periodType; // "MONTH", "QUARTER", "YEAR"

    @Column(name = "target_period", nullable = false, length = 20)
    private String targetPeriod; // Lưu giá trị: "03-2026", "Q1-2026", "2026"

    @Column(name = "target_leads")
    private Integer targetLeads;

    @Column(name = "target_revenue", precision = 15, scale = 2)
    private BigDecimal targetRevenue;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "deadline")
    private LocalDate deadline;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}