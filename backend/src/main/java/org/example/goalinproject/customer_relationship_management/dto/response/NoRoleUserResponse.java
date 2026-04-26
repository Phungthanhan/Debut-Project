package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NoRoleUserResponse {
    private Long id;
    private String fullName;
    private String email;
}