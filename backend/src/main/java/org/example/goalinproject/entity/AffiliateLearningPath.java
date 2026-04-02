package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "affiliate_learning_paths")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AffiliateLearningPath {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "status", length = 50)
    @Builder.Default
    private String status = "ACTIVE";

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // 🔥 THÊM MỚI: Đánh dấu đây là lộ trình Tự động gán cho Affiliate mới
    @Column(name = "is_default_for_affiliate")
    @Builder.Default
    private Boolean isDefaultForAffiliate = false;


    // 🔥 THÊM MỚI: Thời gian tối đa để hoàn thành lộ trình (tính bằng ngày)
    @Column(name = "duration_days")
    @Builder.Default
    private Integer durationDays = 0; // 0 nghĩa là không giới hạn thời gian
}