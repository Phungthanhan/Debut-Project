package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.request.RegisterAvailabilityRequest;
import org.example.goalinproject.coaching_group.dto.response.CoachAvailabilityResponse;
import org.example.goalinproject.coaching_group.service.CoachDashboardService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/coach")
@RequiredArgsConstructor
public class CoachDashboardController {

    private final CoachDashboardService coachDashboardService;

    // API 5.1: Giảng viên xem lịch rảnh đã đăng ký
    @GetMapping("/availability")
    // Giả định bạn có Role INSTRUCTOR hoặc COACH trong hệ thống
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ApiResponse<List<CoachAvailabilityResponse>> getMyAvailabilities(
            @CurrentUser User currentUser) {

        List<CoachAvailabilityResponse> response = coachDashboardService.getAvailabilities(currentUser.getId());

        return ApiResponse.<List<CoachAvailabilityResponse>>builder()
                .code(1000)
                .message("Lấy lịch rảnh thành công")
                .result(response)
                .build();
    }

    // API 5.2: Giảng viên đăng ký lịch rảnh
    @PostMapping("/availability")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ApiResponse<Boolean> registerAvailabilities(
            @RequestBody RegisterAvailabilityRequest request,
            @CurrentUser User currentUser) {

        Boolean result = coachDashboardService.registerAvailabilities(currentUser.getId(), request);

        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Cập nhật lịch rảnh thành công")
                .result(result)
                .build();
    }
}
