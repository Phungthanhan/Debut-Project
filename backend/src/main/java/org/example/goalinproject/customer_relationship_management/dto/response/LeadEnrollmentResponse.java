package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class LeadEnrollmentResponse {
    private Long enrollmentId;
    private Long campaignId;
    private String campaignName;
    private Long currentNodeId;
    private String nodeName; // "Gửi Email Chào mừng", "Chờ 2 ngày"...
    private String status;
    private LocalDateTime executeAt;
}
