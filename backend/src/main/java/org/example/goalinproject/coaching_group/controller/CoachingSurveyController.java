package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.request.SubmitSurveyRequest;
import org.example.goalinproject.coaching_group.dto.response.PendingSurveyResponse;
import org.example.goalinproject.coaching_group.dto.response.SubmitSurveyResponse;
import org.example.goalinproject.coaching_group.service.CoachingSurveyService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/coaching-surveys")
@RequiredArgsConstructor
public class CoachingSurveyController {

    private final CoachingSurveyService coachingSurveyService;

    @GetMapping("/pending")
    public ApiResponse<PendingSurveyResponse> getPendingSurvey(@CurrentUser User currentUser) {

        PendingSurveyResponse response = coachingSurveyService.getPendingSurvey(currentUser.getId());

        String message = (response == null) ? "Bạn không có bài khảo sát nào đang nợ" : "Success";

        return ApiResponse.<PendingSurveyResponse>builder()
                .code(1000)
                .message(message)
                .result(response) // Trả về null nếu không có, Frontend tự ẩn màn hình Khảo sát
                .build();
    }

    @PostMapping("/{survey_id}/submit")
    public ApiResponse<SubmitSurveyResponse> submitSurvey(
            @PathVariable("survey_id") Long surveyId,
            @RequestBody SubmitSurveyRequest request,
            @CurrentUser User currentUser) {

        SubmitSurveyResponse response = coachingSurveyService.submitSurvey(currentUser.getId(), surveyId, request);

        return ApiResponse.<SubmitSurveyResponse>builder()
                .code(1000)
                .message("Nộp khảo sát thành công")
                .result(response)
                .build();
    }
}
