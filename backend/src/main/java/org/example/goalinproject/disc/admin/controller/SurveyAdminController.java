package org.example.goalinproject.disc.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.DiscPermissions;
import org.example.goalinproject.common.constant.HollandPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.admin.dto.request.CreateSurveyQuestionRequest;
import org.example.goalinproject.disc.admin.dto.request.CreateSurveyRequest;
import org.example.goalinproject.disc.admin.dto.response.SurveyQuestionResponse;
import org.example.goalinproject.disc.admin.dto.response.SurveyResponse;
import org.example.goalinproject.disc.admin.service.SurveyAdminService;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/surveys")
@RequiredArgsConstructor
public class SurveyAdminController {

    private final SurveyAdminService surveyAdminService;

    @GetMapping
    @PreAuthorize("hasAuthority('" + DiscPermissions.SURVEY_VIEW + "')")
    public ApiResponse<List<SurveyResponse>> getAllSurveys() {

        List<SurveyResponse> result = surveyAdminService.getAllSurveys();

        return ApiResponse.<List<SurveyResponse>>builder()
                .code(1000)
                .message("Lấy danh sách biểu mẫu Khảo sát thành công")
                .result(result)
                .build();
    }

    @PostMapping
    // Bạn thay đổi quyền 'SURVEY_MANAGE' thành Constant trong hệ thống của bạn nhé
    @PreAuthorize("hasAuthority('" + DiscPermissions.SURVEY_MANAGE + "')")
    public ApiResponse<SurveyResponse> createSurvey(
            @CurrentUser User user,
            @RequestBody @Valid CreateSurveyRequest request) {

        SurveyResponse result = surveyAdminService.createSurvey(user.getId(), request);

        return ApiResponse.<SurveyResponse>builder()
                .code(1000)
                .message("Tạo biểu mẫu Khảo sát thành công")
                .result(result)
                .build();
    }

    @PostMapping("/{surveyId}/questions")
    @PreAuthorize("hasAuthority('" + DiscPermissions.SURVEY_MANAGE + "')")
    public ApiResponse<SurveyQuestionResponse> addQuestionToSurvey(
            @CurrentUser User user,
            @PathVariable Long surveyId,
            @RequestBody @Valid CreateSurveyQuestionRequest request) {

        SurveyQuestionResponse result = surveyAdminService.addQuestionToSurvey(user.getId(), surveyId, request);

        return ApiResponse.<SurveyQuestionResponse>builder()
                .code(1000)
                .message("Thêm câu hỏi vào Survey thành công")
                .result(result)
                .build();
    }

    @GetMapping("/{surveyId}/questions")
    // Tùy chỉnh quyền VIEW của hệ thống bạn
    @PreAuthorize("hasAuthority('" + DiscPermissions.SURVEY_VIEW + "')")
    public ApiResponse<List<SurveyQuestionResponse>> getSurveyQuestions(
            @PathVariable Long surveyId) {

        List<SurveyQuestionResponse> result = surveyAdminService.getSurveyQuestions(surveyId);

        return ApiResponse.<List<SurveyQuestionResponse>>builder()
                .code(1000)
                .message("Lấy cấu trúc form khảo sát thành công")
                .result(result)
                .build();
    }

    @PutMapping("/{surveyId}/questions/{questionId}")
    @PreAuthorize("hasAuthority('" + DiscPermissions.SURVEY_MANAGE + "')")
    public ApiResponse<SurveyQuestionResponse> updateQuestion(
            @CurrentUser User user,
            @PathVariable Long surveyId,
            @PathVariable Long questionId,
            @RequestBody @Valid CreateSurveyQuestionRequest request) { // Tái sử dụng Request DTO tạo mới

        SurveyQuestionResponse result = surveyAdminService.updateQuestion(user.getId(), surveyId, questionId, request);

        return ApiResponse.<SurveyQuestionResponse>builder()
                .code(1000)
                .message("Cập nhật câu hỏi thành công")
                .result(result)
                .build();
    }

    @DeleteMapping("/{surveyId}/questions/{questionId}")
    @PreAuthorize("hasAuthority('" + DiscPermissions.SURVEY_MANAGE + "')")
    public ApiResponse<Void> deleteQuestion(
            @PathVariable Long surveyId,
            @PathVariable Long questionId) {

        surveyAdminService.deleteQuestion(surveyId, questionId);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Xóa câu hỏi thành công")
                .build();
    }

    @PatchMapping("/{surveyId}/status")
    @PreAuthorize("hasAuthority('" + DiscPermissions.SURVEY_MANAGE + "')")
    public ApiResponse<Void> updateSurveyStatus(
            @PathVariable Long surveyId,
            @RequestBody Map<String, Boolean> request) {

        Boolean isActive = request.get("isActive");
        surveyAdminService.updateSurveyStatus(surveyId, isActive); // Bạn tự viết logic đổi trạng thái trong Impl nhé (findById -> setIsActive -> save)

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật trạng thái thành công")
                .build();
    }
}
