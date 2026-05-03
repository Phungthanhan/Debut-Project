package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class LeadListResponse {
    private Long id;
    private Long studentId;
    private Long stageId;
    private Long pipelineId;
    private BigDecimal expectedRevenue;
    private Long assignedTo;
    private String assigneeEmail;
    private String utmSource;
    private LocalDateTime createdAt;
    // Thêm vào LeadListResponse.java
    private String studentName;
    private String phone;
    private LocalDateTime slaDeadline;
    private LocalDateTime firstInteractionAt;
    private LocalDateTime nextActionAt;
    private String nextActionNote;

    public boolean getIsSlaViolated() {
        if (firstInteractionAt != null) return false;
        if (slaDeadline == null) return false;
        return LocalDateTime.now().isAfter(slaDeadline);
    }
}
