package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PayFinalResponse {
    private String status;

    @JsonProperty("zoom_link")
    private String zoomLink;
}