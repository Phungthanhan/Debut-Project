package org.example.goalinproject.operating.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PublishRecapResponse {
    @JsonProperty("message")
    private String message;

    @JsonProperty("sent_at")
    private LocalDateTime sentAt;
}
