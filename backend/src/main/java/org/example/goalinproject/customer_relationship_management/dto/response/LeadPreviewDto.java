package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LeadPreviewDto {
    private Long id;
    private String name;
    private String phone;
    private Long stageId;
    private Long assignedTo;
}
