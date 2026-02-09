package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "services") // Map đúng tên bảng trong ERD (số 13)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceEntity { // Đặt tên Class là ServiceEntity để tránh trùng tên với @Service của Spring
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String code;

    @Column(name = "name", length = 255, nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description; // 🔥 LƯU Ý: Sẽ chứa HTML mô tả quyền lợi

    @ManyToOne
    @JoinColumn(name = "class_type_id")
    private ClassType classType;

    @Column(name = "default_price")
    private BigDecimal defaultPrice;

    @Column(name = "target_student_count")
    private Integer targetStudentCount;

    @Column(name = "min_student_count")
    private Integer minStudentCount;

    @Column(name = "is_public")
    private Boolean isPublic;

    @Column(name = "is_active")
    private Boolean isActive;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
