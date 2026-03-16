package org.example.goalinproject.auth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.dto.request.*;
import org.example.goalinproject.auth.security.SecurityUtils;
import org.example.goalinproject.auth.service.AuthenticationService;
import org.example.goalinproject.auth.service.PermissionService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.auth.dto.response.LoginResponse;
import org.example.goalinproject.repository.UserRepository;
import org.example.goalinproject.user.dto.response.UserResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.user.dto.request.RegisterInstructorRequest;
import org.example.goalinproject.user.dto.request.RegisterStudentRequest;
import org.example.goalinproject.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {
    private final UserService userService;
    private final AuthenticationService authenticationService;
    private final PermissionService permissionService;
    private final UserRepository userRepository;

    @PostMapping("/social-login")
    public ApiResponse<LoginResponse> socialLogin(@RequestBody SocialLoginRequest request) {
        return ApiResponse.<LoginResponse>builder()
                .result(authenticationService.loginWithSocial(request))
                .build();
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        return ApiResponse.<LoginResponse>builder()
                .result(authenticationService.authenticate(request))
                .build();
    }

    @PostMapping("/register/student")
    public ApiResponse<UserResponse> registerStudent(@RequestBody @Valid RegisterStudentRequest request) {
        return ApiResponse.<UserResponse>builder()
                .code(1000)
                .result(authenticationService.registerStudent(request))
                .build();
    }

    @PostMapping("/register/instructor")
    public ApiResponse<UserResponse> registerInstructor(@RequestBody @Valid RegisterInstructorRequest request) {
        return ApiResponse.<UserResponse>builder()
                .code(1000)
                .message("Đăng ký thành công, vui lòng chờ duyệt hồ sơ")
                .result(authenticationService.registerInstructor(request))
                .build();
    }

    @PostMapping("/refresh")
    public ApiResponse<LoginResponse> refresh(@RequestBody RefreshRequest request) {
        return ApiResponse.<LoginResponse>builder()
                .code(1000)
                .result(authenticationService.refreshToken(request))
                .build();
    }

    @PostMapping("/forgot-password")
    public ApiResponse<Void> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        authenticationService.forgotPassword(request.getEmail());
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Nếu email tồn tại, hệ thống đã gửi hướng dẫn đặt lại mật khẩu")
                .build();
    }

    @PostMapping("/reset-password")
    public ApiResponse<Void> resetPassword(@RequestBody @Valid ResetPasswordRequest request) {
        authenticationService.resetPassword(request);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đặt lại mật khẩu thành công")
                .build();
    }

    @GetMapping("/password-policy")
    public ApiResponse<Map<String, Object>> getPasswordPolicy() {
        return ApiResponse.<Map<String, Object>>builder()
                .result(Map.of("minLength", 8, "requireSpecialChar", true, "requireDigit", true))
                .build();
    }

    // --- NHÓM API RIÊNG TƯ (CẦN TOKEN) ---

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestBody LogoutRequest request) {
        authenticationService.logout(request);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đăng xuất thành công")
                .build();
    }

    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> changePassword(
            @CurrentUser User user,
            @RequestBody @Valid ChangePasswordRequest request
    ) {
        authenticationService.changePassword(user, request);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đổi mật khẩu thành công")
                .build();
    }

    @GetMapping("/me/permissions")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<String>> getMyPermissions() {
        // Lấy User từ Security Context (hoặc dùng annotaion @CurrentUser User user nếu bạn đã setup)
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        return ApiResponse.<List<String>>builder()
                .code(1000)
                .result(permissionService.getUserPermissions(user.getId()))
                .build();
    }

    @GetMapping("/me/authorities")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Object> getMyAuthorities() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        return ApiResponse.builder()
                .code(1000)
                .result(authentication.getAuthorities())
                .build();
    }
}
