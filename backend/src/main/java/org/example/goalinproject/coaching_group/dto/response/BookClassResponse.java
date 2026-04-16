package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BookClassResponse {
    private String status;

    @JsonProperty("pool_id")
    private Long poolId;
}
