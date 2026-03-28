package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.customer_relationship_management.enums.TaskStatus;

import java.time.LocalDateTime;

@Data
@Builder
public class TaskListResponse {
    private Long id;
    private Long leadId;
    private String taskType;
    private String subject;
    private String description;
    private LocalDateTime dueDate;
    private TaskStatus status;
    private LocalDateTime createdAt;

    // Gợi ý: Frontend sẽ cần hiển thị Tên khách hàng. Ở tầng Service bạn có thể
    // fetch tên từ bảng student_profiles map vào đây.
    private String leadName;
}
