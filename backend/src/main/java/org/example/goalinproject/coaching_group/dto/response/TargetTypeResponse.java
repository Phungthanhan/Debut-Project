package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TargetTypeResponse {
    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("target_type")
    private String targetType;
}
