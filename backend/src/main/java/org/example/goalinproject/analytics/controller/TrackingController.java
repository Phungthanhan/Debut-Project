package org.example.goalinproject.analytics.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.analytics.dto.response.TrackingResolveResponse;
import org.example.goalinproject.analytics.service.AffiliateAnalyticsService;
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tracking")
@RequiredArgsConstructor
public class TrackingController {

    private final AffiliateAnalyticsService analyticsService;

    // API 5.1: Phân tích Link giới thiệu (Public)
    @GetMapping("/resolve")
    public ApiResponse<TrackingResolveResponse> resolveCode(@RequestParam("ref") String refCode) {
        return ApiResponse.<TrackingResolveResponse>builder()
                .code(1000)
                .message("Success")
                .result(analyticsService.resolveReferralCode(refCode))
                .build();
    }
}
