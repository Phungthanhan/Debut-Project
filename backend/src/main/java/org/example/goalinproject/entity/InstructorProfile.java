package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.user.enums.TeachingStatus;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "instructor_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstructorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * User là giảng viên
     * 1-1, user_id UNIQUE
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    @Column(name = "full_name ")
    private String fullName;

    @Column(name = "phone")
    private String phone;

    @Column(name = "avatar", columnDefinition = "TEXT")
    private String avatar;

    @Column(name = "address")
    private String address;

    /**
     * Link CV
     */
    @Column(name = "cv_url", columnDefinition = "TEXT")
    private String cvUrl;

    /**
     * Trạng thái giảng dạy
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "teaching_status", nullable = false)
    private TeachingStatus teachingStatus;

    /**
     * Điểm đánh giá nội bộ
     */
    @Column(name = "internal_rating_score", precision = 10, scale = 2)
    private BigDecimal internalRatingScore;
    @Column(name = "disc_type", length = 5)
    private String discType;

    /**
     * Có được phân lớp hay không
     */
    @Column(name = "can_be_assigned_class")
    private Boolean canBeAssignedClass = false;

    /**
     * Thời điểm tạo profile
     */
    @Column(name = "created_at", insertable = false, updatable = false) // DB tự sinh
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false) // DB tự sinh
    private LocalDateTime updatedAt;
    /**
     * Certificates của giảng viên
     */
    @Column(name = "certificates", columnDefinition = "TEXT")
    private String certificates;
}
