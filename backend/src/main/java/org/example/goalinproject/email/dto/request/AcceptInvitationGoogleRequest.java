package org.example.goalinproject.email.dto.request;

import lombok.Data;

@Data
public class AcceptInvitationGoogleRequest {
    private String token;
    private String googleIdToken;
    private String googleEmail;
    private String fullName;
    private String avatarUrl;
    private String googleId;
}
