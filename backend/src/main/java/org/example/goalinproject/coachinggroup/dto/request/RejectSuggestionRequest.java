package org.example.goalinproject.coachinggroup.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class RejectSuggestionRequest {
    @JsonProperty("temp_group_id")
    private Long tempGroupId; // ID của lớp Planning

    @JsonProperty("reason")
    private String reason;    // Lý do từ chối (Ghi log)
}
