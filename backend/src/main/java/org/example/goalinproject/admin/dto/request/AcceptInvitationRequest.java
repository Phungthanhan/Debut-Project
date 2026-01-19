package org.example.goalinproject.admin.dto.request;

import lombok.Data;

@Data
public class AcceptInvitationRequest {
    private String token;
    private String password;
    private String fullName;
}
