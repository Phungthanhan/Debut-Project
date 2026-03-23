package org.example.goalinproject.common.notification.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NotificationResponse {
    private Long id;
    private String title;
    private String content;

    @JsonProperty("is_read")
    private boolean isRead;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    private String type; // SYSTEM, LEARNING, DISC...

    // --- BỔ SUNG TRƯỜNG NÀY ---
    @JsonProperty("target_url") // Để khi trả về JSON key sẽ là "target_url"
    private String targetUrl;
}