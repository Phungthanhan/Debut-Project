package org.example.goalinproject.lms.dto.request;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ExtendDeadlineRequest {
    // Admin truyền ngày hết hạn mới xuống
    private LocalDateTime newDeadline;
    private Long pathId;
}