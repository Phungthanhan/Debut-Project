package org.example.goalinproject.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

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

    @Column(name = "current_stage", nullable = false, length = 50)
    @Builder.Default
    private String currentStage = "NEW";

    @Column(name = "total_score")
    @Builder.Default
    private Integer totalScore = 0;

    @Column(name = "lead_type", length = 20)
    @Builder.Default
    private String leadType = "COLD"; // HOT, WARM, COLD

    @Column(name = "assigned_to")
    private Long assignedTo;

    @Column(name = "sla_deadline")
    private LocalDateTime slaDeadline;

    @Version // Phục vụ Optimistic Locking cho Khang kéo thẻ
    @Column(name = "version", nullable = false)
    @Builder.Default
    private Integer version = 1;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false)
    private LocalDateTime updatedAt;

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // --- QUAN HỆ NHIỀU-NHIỀU VỚI BẢNG TAGS ---
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "crm_lead_tags",
            joinColumns = @JoinColumn(name = "lead_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @Builder.Default
    private Set<CrmTag> tags = new HashSet<>();
}
