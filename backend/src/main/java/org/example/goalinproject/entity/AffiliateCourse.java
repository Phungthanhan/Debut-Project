package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "affiliate_courses")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AffiliateCourse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "is_mandatory")
    @Builder.Default
    private Boolean isMandatory = false;

    @Column(name = "order_index")
    @Builder.Default
    private Integer orderIndex = 0;

    // Sẵn tiện thêm luôn 2 cột này phục vụ giao diện (như đã phân tích ở Module 1)
    @Column(name = "thumbnail_url", length = 500)
    private String thumbnailUrl;

    @Column(name = "status", length = 50)
    @Builder.Default
    private String status = "DRAFT";
    @Column(name = "certificate_template_url")
    private String certificateTemplateUrl;

    @Column(name = "certificate_config", columnDefinition = "TEXT")
    private String certificateConfig;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", insertable = false)
    private LocalDateTime updatedAt;

    @Column(name = "category_id")
    private Long categoryId; // Hoặc dùng @ManyToOne nếu bạn mapping thực thể

    @Column(name = "completion_condition")
    private Integer completionCondition;
}