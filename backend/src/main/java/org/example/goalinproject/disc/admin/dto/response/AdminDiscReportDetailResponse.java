package org.example.goalinproject.disc.admin.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDiscReportDetailResponse {

    private Long id; // Report ID

    @JsonProperty("attempt_id")
    private Long attemptId;

    @JsonProperty("user_name")
    private String userName; // Để biết đang sửa bài cho ai

    private String status;

    // JSON gốc của AI (Read-only trên UI)
    @JsonProperty("ai_generated_content")
    private Map<String, Object> aiGeneratedContent;

    // JSON để người sửa (Editable trên UI)
    @JsonProperty("human_edited_content")
    private Map<String, Object> humanEditedContent;
}
