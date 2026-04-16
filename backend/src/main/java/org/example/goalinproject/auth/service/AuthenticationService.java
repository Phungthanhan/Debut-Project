package org.example.goalinproject.auth.service;

import org.example.goalinproject.auth.dto.request.*;
import org.example.goalinproject.auth.dto.response.LoginResponse;
import org.example.goalinproject.user.dto.request.RegisterInstructorRequest;
import org.example.goalinproject.user.dto.request.RegisterStudentRequest;
import org.example.goalinproject.user.dto.response.UserResponse;
import org.example.goalinproject.entity.User;

public interface AuthenticationService {

    // ===== LOGIN =====
    LoginResponse authenticate(LoginRequest request);

    LoginResponse loginWithSocial(SocialLoginRequest request);

    LoginResponse refreshToken(RefreshRequest request);

    void logout(LogoutRequest request);

    // ===== REGISTER =====
    UserResponse registerStudent(RegisterStudentRequest request);

    UserResponse registerInstructor(RegisterInstructorRequest request);

    // ===== PASSWORD =====
    void forgotPassword(String email);

    void resetPassword(ResetPasswordRequest request);

    void changePassword(User user, ChangePasswordRequest request);
}
