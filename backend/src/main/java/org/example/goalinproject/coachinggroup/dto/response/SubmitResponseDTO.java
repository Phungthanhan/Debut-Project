package org.example.goalinproject.coachinggroup.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SubmitResponseDTO {
    @JsonProperty("request_id")
    private Long requestId;

    private String status;
    private String message;
}
