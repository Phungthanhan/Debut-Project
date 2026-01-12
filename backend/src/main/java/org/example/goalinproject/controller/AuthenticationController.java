package org.example.goalinproject.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.dto.request.LoginRequest;
import org.example.goalinproject.dto.response.ApiResponse;
import org.example.goalinproject.dto.response.LoginResponse;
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

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request){
        var result = authenticationService.authenticate(request);

        return ApiResponse.<LoginResponse>builder()
                .result(result)
                .build();
    }
}
