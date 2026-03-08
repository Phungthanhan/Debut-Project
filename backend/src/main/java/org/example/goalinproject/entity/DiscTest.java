package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscTargetType;
import org.example.goalinproject.disc.enums.DiscTestStatus;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "disc_tests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class DiscTest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private String title;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type")
    private DiscTargetType targetType;

    @Column(name = "parent_template_id")
    private Long parentTemplateId; // ID tham chiếu

    private Integer version;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private DiscTestStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_level")
    private AccessLevel accessLevel;

    private BigDecimal price;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "share_token")
    private String shareToken;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    // Audit
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_by", updatable = false)
    private Long createdBy;

    // Bỏ @LastModifiedBy
    @Column(name = "updated_by")
    private Long updatedBy;

    @Column(name = "has_holland_test")
    private Boolean hasHollandTest;

    @Column(name = "linked_survey_id")
    private Long linkedSurveyId;


    @OneToMany(mappedBy = "discTest", fetch = FetchType.LAZY)
    private List<DiscQuestion> questions;
}
