package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskCreateRequest {
    private Long leadId;
    private String taskType; // CALL, EMAIL, MEETING, CHAT
    private String subject;
    private String description;
    private LocalDateTime dueDate;
}
