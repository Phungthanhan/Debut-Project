package org.example.goalinproject.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.dto.response.ApiResponse;
import org.example.goalinproject.dto.response.UserResponse;
import org.example.goalinproject.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users") // -> Đường dẫn thực tế: /api/v1/users
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me") // -> Đường dẫn thực tế: /api/v1/users/me
    public ApiResponse<UserResponse> getMyInfo() {
        return ApiResponse.<UserResponse>builder()
                .result(userService.getMyInfo())
                .build();
    }
}