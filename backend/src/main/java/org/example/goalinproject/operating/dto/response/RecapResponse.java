package org.example.goalinproject.operating.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.operating.dto.RecapAttachmentDto;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class RecapResponse {
    @JsonProperty("schedule_id")
    private Long scheduleId;

    @JsonProperty("title")
    private String title;

    @JsonProperty("content_html")
    private String contentHtml;

    @JsonProperty("attachments")
    private List<RecapAttachmentDto> attachments;

    @JsonProperty("last_updated_at")
    private LocalDateTime lastUpdatedAt;

    @JsonProperty("status")
    private String status; // DRAFT hoặc SENT
}
