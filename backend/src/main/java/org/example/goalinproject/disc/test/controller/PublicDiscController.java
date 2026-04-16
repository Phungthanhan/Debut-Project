package org.example.goalinproject.disc.test.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.test.dto.response.DiscInviteInfoResponse;
import org.example.goalinproject.disc.test.service.ClientDiscTestService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/public/disc") // Prefix public để config Security cho qua
@RequiredArgsConstructor
public class PublicDiscController {

    private final ClientDiscTestService discTestService;

    // API 6: Validate Invite Token (Public)
    @GetMapping("/invite/{token}")
    public ApiResponse<DiscInviteInfoResponse> validateInviteToken(@PathVariable String token) {

        DiscInviteInfoResponse result = discTestService.validateInviteToken(token);

        return ApiResponse.<DiscInviteInfoResponse>builder()
                .code(1000)
                .message("Token hợp lệ")
                .result(result)
                .build();
    }
}
