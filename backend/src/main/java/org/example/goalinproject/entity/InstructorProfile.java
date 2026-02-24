package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.user.enums.TeachingStatus;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "instructor_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class InstructorProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Quan hệ 1-1 chặt chẽ nên giữ nguyên Object User
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "avatar")
    private String avatar;

    @Column(name = "phone")
    private String phone;

    @Column(name = "disc_type")
    private String discType;

    @Column(name = "cv_url", columnDefinition = "TEXT")
    private String cvUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "teaching_status", nullable = false)
    private TeachingStatus teachingStatus;

    @Column(name = "internal_rating_score", precision = 10, scale = 2)
    private BigDecimal internalRatingScore;

    @Column(name = "can_be_assigned_class")
    @Builder.Default
    private Boolean canBeAssignedClass = false;

    @Column(name = "certificates", columnDefinition = "TEXT")
    private String certificates;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "address")
    private String address;

    /**
     * Giới thiệu ngắn về giảng viên
     */
    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    /**
     * Chuyên môn (VD: Java Backend, ReactJS...)
     */
    @Column(name = "expertise")
    private String expertise;
}