package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.customer_relationship_management.enums.LeadStage;
import org.example.goalinproject.customer_relationship_management.enums.LeadType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "crm_leads")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmLead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "class_id")
    private Long classId;

    // --- CÁC TRƯỜNG MỚI CHO CRM ĐỘNG & TRACKING ---
    @Column(name = "pipeline_id")
    private Long pipelineId;

    @Column(name = "stage_id")
    private Long stageId;

    @Column(name = "lost_reason_id")
    private Long lostReasonId;

    @Column(name = "utm_source", length = 255)
    private String utmSource;

    @Column(name = "utm_campaign", length = 255)
    private String utmCampaign;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "phone", unique = true)
    private String phone;

    @Column(name = "email")
    private String email;

    // Xử lý cột JSONB trong Hibernate 6
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "custom_data", columnDefinition = "jsonb")
    private Map<String, Object> customData;
    // ----------------------------------------------

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "tag_ids", columnDefinition = "bigint[]")
    private List<Long> tagIds = new ArrayList<>();

    @Column(name = "total_score")
    @Builder.Default
    private Integer totalScore = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "lead_type", length = 20)
    @Builder.Default
    private LeadType leadType = LeadType.COLD;

    @Column(name = "assigned_to")
    private Long assignedTo;

    @Column(name = "sla_deadline")
    private LocalDateTime slaDeadline;

    @Version
    @Column(name = "version", nullable = false)
    @Builder.Default
    private Integer version = 1;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", insertable = false)
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private Long updatedBy;

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ID của dịch vụ mà khách hàng đang quan tâm
    @Column(name = "service_id")
    private Long serviceId;

    // Doanh thu dự kiến
    @Column(name = "expected_revenue", precision = 15, scale = 2)
    private BigDecimal expectedRevenue;

    // Thời gian dự kiến chốt đơn
    @Column(name = "expected_closing_date")
    private LocalDateTime expectedClosingDate;

    // ID của CTV giới thiệu Lead này (Trỏ về affiliate_profiles.user_id)
    @Column(name = "referrer_affiliate_id")
    private Long referrerAffiliateId;

    // Lần cuối cùng Sale tương tác với khách
    @Column(name = "last_interaction_at")
    private LocalDateTime lastInteractionAt;

    // Doanh thu THỰC TẾ thu được (Thay vì chỉ là expectedRevenue dự kiến)
    @Column(name = "actual_revenue", precision = 15, scale = 2)
    private BigDecimal actualRevenue;

    // Mã giao dịch / Mã chuyển khoản để kế toán đối soát
    @Column(name = "transaction_code", length = 255)
    private String transactionCode;

    // 🌟 Thêm trường này vào CrmLead.java
    @Column(name = "is_subscribed_email")
    @Builder.Default
    private Boolean isSubscribedEmail = true; // Mặc định khách mới vào là được gửi

    @Column(name = "first_interaction_at")
    private LocalDateTime firstInteractionAt;

    @Column(name = "next_action_at")
    private LocalDateTime nextActionAt;

    @Column(name = "next_action_note")
    private String nextActionNote;
}