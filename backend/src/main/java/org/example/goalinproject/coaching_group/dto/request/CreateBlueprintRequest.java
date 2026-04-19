package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateBlueprintRequest {
    private String name;

    @JsonProperty("prerequisiteId")
    private Long prerequisiteId;

    @JsonProperty("matchingTags")
    private List<String> matchingTags;

    @JsonProperty("durationMinutes")
    private Integer durationMinutes;

    @JsonProperty("defaultPrice")
    private BigDecimal defaultPrice; // Nên truyền giá tiền của buổi này vào

    @JsonProperty("matchingRule")
    private String matchingRule;

    private String description;
    private Long surveyId;
}