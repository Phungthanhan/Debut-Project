package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PipelinePoolSummaryResponse {
    private Long pipelineId;
    private String pipelineName;
    private long unassignedCount; // Số lượng cá trong ao (assigned_to IS NULL)
    private long totalLeads;      // Tổng số khách trong luồng này
}
