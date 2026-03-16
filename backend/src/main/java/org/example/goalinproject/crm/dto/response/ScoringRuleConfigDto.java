// File: src/main/java/org/example/goalinproject/crm/dto/ScoringRuleConfigDto.java
package org.example.goalinproject.crm.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScoringRuleConfigDto {

    private RatingWeight ratingWeight;
    private DiscWeight discWeight;
    private AttendanceWeight attendanceWeight;
    private Threshold threshold;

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
        @JsonProperty("100_percent")
        private Integer percent100;
        @JsonProperty("above_80_percent")
        private Integer above80Percent;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Threshold {

        @JsonProperty("hot_min")
        @Min(value = 0, message = "Điểm không được âm")
        private Integer hotMin;
        @JsonProperty("warm_min")
        private Integer warmMin;
    }
}