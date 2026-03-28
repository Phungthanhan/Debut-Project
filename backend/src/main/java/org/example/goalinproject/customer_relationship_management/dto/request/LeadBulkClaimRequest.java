package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class LeadBulkClaimRequest {
    private List<Long> leadIds;
}
