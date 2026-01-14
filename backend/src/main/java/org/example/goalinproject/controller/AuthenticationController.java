package org.example.goalinproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.dto.request.*;
import org.example.goalinproject.dto.response.ApiResponse;
import org.example.goalinproject.dto.response.LoginResponse;
import org.example.goalinproject.dto.response.UserResponse;
import org.example.goalinproject.service.AuthenticationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/social-login")
    public ApiResponse<LoginResponse> socialLogin(@RequestBody SocialLoginRequest request) {
        return ApiResponse.<LoginResponse>builder()
                .result(authenticationService.loginWithSocial(request))
                .build();
    }
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request){
        var result = authenticationService.authenticate(request);

        return ApiResponse.<LoginResponse>builder()
                .result(result)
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
        var result = authenticationService.refreshToken(request);

        return ApiResponse.<LoginResponse>builder()
                .code(1000)
                .result(result)
                .build();
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestBody LogoutRequest request) {
        authenticationService.logout(request);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đăng xuất thành công")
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

    @PostMapping("/change-password")
    // @PreAuthorize("isAuthenticated()") // Bạn có thể thêm dòng này để chắc chắn API này yêu cầu đăng nhập, dù SecurityConfig đang để public cho /auth/**
    public ApiResponse<Void> changePassword(@RequestBody @Valid ChangePasswordRequest request) {
        authenticationService.changePassword(request);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đổi mật khẩu thành công")
                .build();
    }
}
