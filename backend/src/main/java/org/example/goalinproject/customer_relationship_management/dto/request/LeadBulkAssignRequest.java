package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class LeadBulkAssignRequest {
    private List<Long> leadIds;
    private Long assigneeId;
}