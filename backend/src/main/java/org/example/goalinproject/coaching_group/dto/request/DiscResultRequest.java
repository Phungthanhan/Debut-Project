package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
public class DiscResultRequest {
    @JsonProperty("disc_type")
    private String discType;

    private Map<String, Integer> scores;
}
