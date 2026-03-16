<<<<<<< HEAD
// File: src/main/java/org/example/goalinproject/crm/entity/CrmLead.java
package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.crm.enums.LeadStage;
import org.example.goalinproject.crm.enums.LeadType;
import org.example.goalinproject.entity.CrmTag;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
=======
package org.example.goalinproject.entity;


import jakarta.persistence.*;
import lombok.*;
>>>>>>> 8b44d6e85f8ad5fdc2f365c75c02069259fda869

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "crm_leads")
@Getter
@Setter
<<<<<<< HEAD
@NoArgsConstructor
@AllArgsConstructor
@Builder
=======
@Builder
@NoArgsConstructor
@AllArgsConstructor
>>>>>>> 8b44d6e85f8ad5fdc2f365c75c02069259fda869
public class CrmLead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id")
<<<<<<< HEAD
    private Long studentId; // Tham chiếu sang users/student_profiles

    @Column(name = "class_id")
    private Long classId; // Nguồn gốc sinh ra Lead (Tham chiếu classes)

    @Enumerated(EnumType.STRING)
    @Column(name = "current_stage", nullable = false, length = 50)
    @Builder.Default
    private LeadStage currentStage = LeadStage.NEW;

    @Enumerated(EnumType.STRING)
    @Column(name = "lead_type", length = 20)
    @Builder.Default
    private LeadType leadType = LeadType.COLD;
=======
    private Long studentId;

    @Column(name = "class_id")
    private Long classId;

    @Column(name = "current_stage", nullable = false, length = 50)
    @Builder.Default
    private String currentStage = "NEW";

>>>>>>> 8b44d6e85f8ad5fdc2f365c75c02069259fda869
    @Column(name = "total_score")
    @Builder.Default
    private Integer totalScore = 0;

<<<<<<< HEAD
    @Column(name = "assigned_to")
    private Long assignedTo; // ID nhân viên Sale đang phụ trách

    @Column(name = "sla_deadline")
    private LocalDateTime slaDeadline; // Hạn chót xử lý trước khi bật cảnh báo đỏ

    // 🔥 VŨ KHÍ XỬ LÝ ĐỤNG ĐỘ (OPTIMISTIC LOCKING) CHO REAL-TIME KANBAN
    @Version
=======
    @Column(name = "lead_type", length = 20)
    @Builder.Default
    private String leadType = "COLD"; // HOT, WARM, COLD

    @Column(name = "assigned_to")
    private Long assignedTo;

    @Column(name = "sla_deadline")
    private LocalDateTime slaDeadline;

    @Version // Phục vụ Optimistic Locking cho Khang kéo thẻ
>>>>>>> 8b44d6e85f8ad5fdc2f365c75c02069259fda869
    @Column(name = "version", nullable = false)
    @Builder.Default
    private Integer version = 1;

    @Column(name = "created_by")
<<<<<<< HEAD
    private Long createdBy; // ID giảng viên note trên lớp

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private Long updatedBy; // 🔥 Thêm trường này để biết ai sửa cuối cùng

    // 🔥 LIÊN KẾT NHIỀU - NHIỀU VỚI BẢNG TAGS
=======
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
>>>>>>> 8b44d6e85f8ad5fdc2f365c75c02069259fda869
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "crm_lead_tags",
            joinColumns = @JoinColumn(name = "lead_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @Builder.Default
    private Set<CrmTag> tags = new HashSet<>();
<<<<<<< HEAD

    // --- Helper Methods để xử lý Tags dễ dàng hơn ---
    public void addTag(CrmTag tag) {
        this.tags.add(tag);
    }

    public void removeTag(CrmTag tag) {
        this.tags.remove(tag);
    }
}
=======
}
>>>>>>> 8b44d6e85f8ad5fdc2f365c75c02069259fda869
