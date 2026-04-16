package org.example.goalinproject.common.notification.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class NotificationConfigResponse {
    private String key;
    private String value;
    private String note;

    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
}