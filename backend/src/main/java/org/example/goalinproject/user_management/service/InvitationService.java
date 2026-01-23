package org.example.goalinproject.user_management.service;

import org.example.goalinproject.entity.User;
import org.example.goalinproject.entity.UserInvitation;
import org.example.goalinproject.user_management.dto.request.AcceptInvitationGoogleRequest;
import org.example.goalinproject.user_management.dto.request.AcceptInvitationRequest;
import org.example.goalinproject.user_management.dto.request.InvitationCreateRequest;

public interface InvitationService {
    UserInvitation createInvitation(InvitationCreateRequest request, Long adminId);
    void resendInvitation(Long id);
    void deleteInvitation(Long id);
    void finalizeInvitation(UserInvitation invitation, User user, String fullName, String avatarUrl);
    User createUserCore(UserInvitation invitation, String password);
    void acceptInvitation(AcceptInvitationRequest request);
    void acceptInvitationWithGoogle(AcceptInvitationGoogleRequest request);
    UserInvitation validateToken(String token);
}
