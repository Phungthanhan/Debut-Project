package org.example.goalinproject.common.notification.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ReminderResponse {
    private Long id;
    private String title;
    private String message;
    private LocalDateTime remindAt;
    private String targetUrl;
    private String type;
}