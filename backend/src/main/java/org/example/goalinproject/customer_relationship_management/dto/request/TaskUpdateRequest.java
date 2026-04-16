package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskUpdateRequest {
    private String taskType;
    private String subject;
    private String description;
    private LocalDateTime dueDate;
}
