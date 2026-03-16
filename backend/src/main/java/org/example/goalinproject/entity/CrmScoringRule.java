package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.crm.dto.response.ScoringRuleConfigDto.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;

@Entity
@Table(name = "crm_scoring_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrmScoringRule {
    @Id
    private Long id = 1L; // Cố định ID = 1

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "rating_weights", columnDefinition = "jsonb")
    private RatingWeight ratingWeights;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "disc_weights", columnDefinition = "jsonb")
    private DiscWeight discWeights;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "attendance_weights", columnDefinition = "jsonb")
    private AttendanceWeight attendanceWeights;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "thresholds", columnDefinition = "jsonb")
    private Threshold thresholds;

    @Column(name = "updated_by")
    private Long updatedBy;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}