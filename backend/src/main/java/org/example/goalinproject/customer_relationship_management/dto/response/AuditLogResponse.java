package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class AuditLogResponse {
    private Long id;
    private String actionType;
    private String description;
    private Long createdBy;
    private String creatorName; // Tên người thực hiện
    private LocalDateTime createdAt;
}
