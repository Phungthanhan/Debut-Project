package org.example.goalinproject.coachinggroup.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CreateFinalizeRequest {
    @JsonProperty("requestId")
    private Long requestId;

    @JsonProperty("bankCode") // Sửa luôn cái này cho đồng bộ nếu cần
    private String bankCode;
}
