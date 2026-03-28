package org.example.goalinproject.commission.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PolicyResponse {
    private Long id;
    private String name;

    @JsonProperty("is_active")
    private Boolean isActive;
}
