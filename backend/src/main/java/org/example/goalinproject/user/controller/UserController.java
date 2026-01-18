package org.example.goalinproject.user.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.user.dto.response.UserResponse;
import org.example.goalinproject.user.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users") // -> Đường dẫn thực tế: /api/v1/users
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me") // -> Đường dẫn thực tế: /api/v1/users/me
    public ApiResponse<UserResponse> getMyInfo(@CurrentUser User user) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.getMyInfo(user))
                .build();
    }
}