package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FallbackJobResponse {
    @JsonProperty("notifications_sent")
    private Integer notificationsSent;

    @JsonProperty("classes_upscaled")
    private Integer classesUpscaled;
}
