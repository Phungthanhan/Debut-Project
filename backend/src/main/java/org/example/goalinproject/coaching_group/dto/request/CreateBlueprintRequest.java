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

    @JsonProperty("requiredTags")
    private List<String> requiredTags;

    @JsonProperty("defaultPrice")
    private BigDecimal defaultPrice; // Nên truyền giá tiền của buổi này vào

    private String description;
    private Long surveyId;
}