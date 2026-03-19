package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.response.CoachingPackageResponse;
import org.example.goalinproject.coaching_group.service.CoachingPackageService;
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/packages")
@RequiredArgsConstructor
public class CoachingPackageController {

    private final CoachingPackageService coachingPackageService;

    @GetMapping
    public ApiResponse<List<CoachingPackageResponse>> getPackages() {
        return ApiResponse.<List<CoachingPackageResponse>>builder()
                .code(1000)
                .message("Success")
                .result(coachingPackageService.getActivePackages())
                .build();
    }
}
