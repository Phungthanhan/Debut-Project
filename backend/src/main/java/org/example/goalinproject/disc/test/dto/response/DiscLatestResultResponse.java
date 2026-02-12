package org.example.goalinproject.disc.test.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class DiscLatestResultResponse {
    @JsonProperty("result_id")
    private Long resultId;

    @JsonProperty("dominant_type")
    private String dominantType;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}
