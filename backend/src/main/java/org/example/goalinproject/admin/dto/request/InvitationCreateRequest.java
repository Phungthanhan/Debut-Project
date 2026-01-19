package org.example.goalinproject.admin.dto.request;

import lombok.Data;

@Data
public class InvitationCreateRequest {
    private String email;
    private Long roleId;
}
