package org.example.goalinproject.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;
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
    private Long id = 1L; // Cố định ID = 1 vì đây là bảng cấu hình 1 dòng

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

    // =========================================================================
    // INNER CLASSES ĐỂ MAP DỮ LIỆU JSONB (Chuyển từ DTO cũ sang đây)
    // Giúp Entity hoàn toàn độc lập, không phụ thuộc vào bất kỳ module nào khác
    // =========================================================================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RatingWeight {
        @JsonProperty("5_star")
        private Integer star5;

        @JsonProperty("4_star")
        private Integer star4;

        @JsonProperty("3_star")
        private Integer star3;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DiscWeight {
        @JsonProperty("per_test")
        private Integer perTest;

        @JsonProperty("max_score")
        private Integer maxScore;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AttendanceWeight {
        @JsonProperty("above_70_percent")
        private Integer above70Percent;

        @JsonProperty("below_70_percent")
        private Integer below70Percent;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Threshold {
        @JsonProperty("hot_min")
        private Integer hotMin;

        @JsonProperty("warm_min")
        private Integer warmMin;
    }
}