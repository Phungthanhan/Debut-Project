package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.example.goalinproject.coaching_group.enums.TargetType;

@Data
public class TargetTypeRequest {
    @JsonProperty("target_type")
    private TargetType targetType;
}
