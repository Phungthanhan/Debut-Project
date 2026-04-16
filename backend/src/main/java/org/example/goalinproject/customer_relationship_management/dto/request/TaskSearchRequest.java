package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import org.example.goalinproject.customer_relationship_management.enums.TaskStatus;

import java.time.LocalDateTime;

@Data
public class TaskSearchRequest {
    private TaskStatus status; // TODO, IN_PROGRESS, COMPLETED, CANCELLED
    private LocalDateTime fromDate;
    private LocalDateTime toDate;
}
