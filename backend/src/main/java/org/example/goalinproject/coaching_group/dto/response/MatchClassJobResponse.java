package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MatchClassJobResponse {
    @JsonProperty("total_new_matches")
    private Integer totalNewMatches;
}
