package org.example.goalinproject.analytics.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TrackingResolveResponse {
    @JsonProperty("owner_user_id")
    private Long ownerUserId;
}
