package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.request.DiscResultRequest;
import org.example.goalinproject.coaching_group.dto.request.TargetTypeRequest;
import org.example.goalinproject.coaching_group.dto.response.DiscResultResponse;
import org.example.goalinproject.coaching_group.dto.response.JourneyStatusResponse;
import org.example.goalinproject.coaching_group.dto.response.TargetTypeResponse;
import org.example.goalinproject.coaching_group.service.CoachingJourneyService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/coaching-journey")
@RequiredArgsConstructor
public class CoachingJourneyController {

    private final CoachingJourneyService coachingJourneyService;

    @PostMapping("/target-type")
    public ApiResponse<TargetTypeResponse> setTargetType(
            @RequestBody TargetTypeRequest request,
            @CurrentUser User currentUser) {

        TargetTypeResponse response = coachingJourneyService.updateTargetType(currentUser.getId(), request);

        return ApiResponse.<TargetTypeResponse>builder()
                .code(1000)
                .message("Chọn lộ trình thành công")
                .result(response)
                .build();
    }

    @PostMapping("/disc-result")
    public ApiResponse<DiscResultResponse> saveDiscResult(
            @RequestBody DiscResultRequest request,
            @CurrentUser User currentUser) {

        DiscResultResponse response = coachingJourneyService.saveDiscResult(currentUser.getId(), request);

        return ApiResponse.<DiscResultResponse>builder()
                .code(1000)
                .message("Lưu kết quả DISC thành công")
                .result(response)
                .build();
    }

    @GetMapping("/status")
    public ApiResponse<JourneyStatusResponse> getJourneyStatus(@CurrentUser User currentUser) {

        JourneyStatusResponse response = coachingJourneyService.getJourneyStatus(currentUser.getId());

        return ApiResponse.<JourneyStatusResponse>builder()
                .code(1000)
                .message("Success")
                .result(response)
                .build();
    }
}
