package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LeadSearchRequest {
    private String keyword;
    private Long stageId;
    private Long assignedTo;
    private String utmSource;
    private LocalDateTime fromDate;
    private LocalDateTime toDate;

    // Thêm 2 trường này để khớp với logic query động ở Impl
    private Long tagId;
    private Integer score;
    // Thêm vào file LeadSearchRequest.java
    private Boolean unassignedOnly; // Nếu true, chỉ lấy khách chưa có người phụ trách
    private Long pipelineId;
}