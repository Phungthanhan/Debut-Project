package org.example.goalinproject.disc.admin.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubmitTestResponse {
    private String message;

    @JsonProperty("result_id")
    private Long resultId; // Chính là attemptId
}
