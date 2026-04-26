package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class RoleAssignRequest {
    private List<Long> userIds;
    private String roleName; // VD: "SALE" hoặc "OFFICE_STAFF"
}