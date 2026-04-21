package org.example.goalinproject.user.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.user.dto.request.UserUpdateRequest;
import org.example.goalinproject.user.dto.response.UserResponse;
import org.example.goalinproject.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")// -> Đường dẫn thực tế: /api/v1/users
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    @GetMapping("/me")
    public ApiResponse<UserResponse> getMyInfo() {
        return ApiResponse.<UserResponse>builder()
                .code(1000)
                .result(userService.getMyInfo())
                .build();
    }
    // API: GET /users/me
    @GetMapping("/user/permissions")
    public ApiResponse<List<String>> getMyPermissions() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        // Lấy danh sách authorities (Spring Security đã load sẵn)
        List<String> permissions = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return ApiResponse.<List<String>>builder()
                .code(1000)
                .result(permissions)
                .build();
    }
    @PutMapping("/me")
    public ApiResponse<UserResponse> updateMyInfo(@RequestBody UserUpdateRequest request) {

        UserResponse updatedUser = userService.updateMyInfo(request);

        return ApiResponse.<UserResponse>builder()
                .code(1000)
                .message("Cập nhật thông tin thành công")
                .result(updatedUser)
                .build();
    }
}