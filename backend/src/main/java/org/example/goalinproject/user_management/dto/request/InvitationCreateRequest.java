package org.example.goalinproject.user_management.dto.request;

import lombok.Data;

@Data
public class InvitationCreateRequest {
    private String email;
    private Long roleId;
}
