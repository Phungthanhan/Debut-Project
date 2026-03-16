// File: src/main/java/org/example/goalinproject/crm/dto/ScoringRuleConfigDto.java
<<<<<<<< HEAD:backend/src/main/java/org/example/goalinproject/crm/dto/response/ScoringRuleConfigDto.java
package org.example.goalinproject.crm.dto.response;
========
package org.example.goalinproject.crm.dto.request;
>>>>>>>> 8b44d6e85f8ad5fdc2f365c75c02069259fda869:backend/src/main/java/org/example/goalinproject/crm/dto/request/ScoringRuleConfigDto.java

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
        @Min(value = 0, message = "Điểm không được âm")
        private Integer hotMin;
        @JsonProperty("warm_min")
        private Integer warmMin;
    }
}