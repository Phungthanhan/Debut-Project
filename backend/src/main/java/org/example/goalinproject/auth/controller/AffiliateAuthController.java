package org.example.goalinproject.auth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.affiliate.dto.request.RegisterAffiliateRequest;
import org.example.goalinproject.affiliate.service.AffiliateOnboardingService;
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth/register/affiliate")
@RequiredArgsConstructor
public class AffiliateAuthController {

    private final AffiliateOnboardingService onboardingService;

    @PostMapping
    public ApiResponse<?> registerAffiliate(@RequestBody @Valid RegisterAffiliateRequest request) {
        return ApiResponse.builder()
                .code(1000)
                .message("Đăng ký thành công mạng lưới đối tác")
                .result(onboardingService.registerAffiliateDownline(request))
                .build();
    }
}
