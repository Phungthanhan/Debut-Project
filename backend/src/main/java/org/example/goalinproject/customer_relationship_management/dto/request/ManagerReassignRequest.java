package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class ManagerReassignRequest {
    private List<Long> leadIds;
    private Long newAssigneeId;
}
