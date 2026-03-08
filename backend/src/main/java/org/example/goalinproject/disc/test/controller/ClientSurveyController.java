package org.example.goalinproject.disc.test.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.test.dto.request.SubmitSurveyRequest;
import org.example.goalinproject.disc.test.dto.response.ClientSurveyResponse;
import org.example.goalinproject.disc.test.dto.response.SurveySubmitResponse;
import org.example.goalinproject.disc.test.service.ClientSurveyService;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/surveys")
@RequiredArgsConstructor
public class ClientSurveyController {

    private final ClientSurveyService clientSurveyService;

    @GetMapping("/{surveyId}")
    @PreAuthorize("isAuthenticated()") // Học sinh đăng nhập là xem được form
    public ApiResponse<ClientSurveyResponse> getSurveyDetail(@PathVariable Long surveyId) {

        ClientSurveyResponse result = clientSurveyService.getSurveyDetail(surveyId);

        return ApiResponse.<ClientSurveyResponse>builder()
                .code(1000)
                .message("Lấy cấu trúc form khảo sát thành công")
                .result(result)
                .build();
    }

    @PostMapping("/{surveyId}/submit")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<SurveySubmitResponse> submitSurvey(
            @CurrentUser User user,
            @PathVariable Long surveyId,
            @RequestParam Long discAttemptId, // Bắt buộc truyền ID bài DISC
            @RequestBody @Valid SubmitSurveyRequest request) {

        SurveySubmitResponse result = clientSurveyService.submitSurvey(user.getId(), surveyId, discAttemptId, request);

        return ApiResponse.<SurveySubmitResponse>builder()
                .code(1000)
                .message("Nộp khảo sát thành công")
                .result(result)
                .build();
    }
}
