package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.request.ConfigureSurveyRulesRequest;
import org.example.goalinproject.coaching_group.dto.request.CreateSurveyRequest;
import org.example.goalinproject.coaching_group.dto.response.SurveyAnalyticsResponse;
import org.example.goalinproject.coaching_group.service.AdminSurveyManagementService;
import org.example.goalinproject.common.constant.CoachingGroupPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.CoachingSurvey;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/coaching-surveys")
@RequiredArgsConstructor
public class AdminSurveyManagementController { // Đổi tên class một chút cho bao quát

    // Tiêm cái Service xịn xò chúng ta vừa code ban nãy vào
    private final AdminSurveyManagementService adminSurveyManagementService;

    @PostMapping("/{survey_id}/rules")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_MAPPING_MANAGE + "')")
    public ApiResponse<Boolean> configureRules(
            @PathVariable("survey_id") Long surveyId,
            @RequestBody ConfigureSurveyRulesRequest request) {

        Boolean result = adminSurveyManagementService.configureSurveyRules(surveyId, request);

        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Cấu hình luật thành công")
                .result(result)
                .build();
    }

    // =================================================================================
    // 1. TẠO BÀI KHẢO SÁT MỚI (ALL-IN-ONE)
    // URL: POST /admin/surveys/full
    // =================================================================================
    @PostMapping("/full")
    // Dùng quyền MANAGE (Tạo sửa)
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_SURVEY_MANAGE + "')")
    public ApiResponse<Boolean> createSurveyWithQuestions(@RequestBody CreateSurveyRequest request) {

        Boolean result = adminSurveyManagementService.createFullSurvey(request);

        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Tạo bài khảo sát thành công")
                .result(result)
                .build();
    }

    // =================================================================================
    // 2. LẤY DANH SÁCH BÀI KHẢO SÁT
    // URL: GET /admin/surveys
    // =================================================================================
    @GetMapping
    // Dùng quyền VIEW (Chỉ xem)
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_SURVEY_VIEW + "')")
    public ApiResponse<List<CoachingSurvey>> getAllSurveys() {

        List<CoachingSurvey> result = adminSurveyManagementService.getAllSurveys();

        return ApiResponse.<List<CoachingSurvey>>builder()
                .code(1000)
                .message("Lấy danh sách khảo sát thành công")
                .result(result)
                .build();
    }

    // =================================================================================
    // 3. LẤY CHI TIẾT 1 BÀI KHẢO SÁT (Để hiện lên form sửa)
    // URL: GET /admin/surveys/{id}
    // =================================================================================
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_SURVEY_VIEW + "')")
    public ApiResponse<CreateSurveyRequest> getSurveyDetail(@PathVariable("id") Long id) {

        CreateSurveyRequest result = adminSurveyManagementService.getSurveyDetail(id);

        return ApiResponse.<CreateSurveyRequest>builder()
                .code(1000)
                .message("Lấy chi tiết khảo sát thành công")
                .result(result)
                .build();
    }

    // =================================================================================
    // 4. XÓA BÀI KHẢO SÁT (XÓA MỀM)
    // URL: DELETE /admin/surveys/{id}
    // =================================================================================
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_SURVEY_MANAGE + "')")
    public ApiResponse<Boolean> deleteSurvey(@PathVariable("id") Long id) {

        Boolean result = adminSurveyManagementService.deleteSurvey(id);

        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Xóa bài khảo sát thành công")
                .result(result)
                .build();
    }

    // =================================================================================
    // 5. CẬP NHẬT BÀI KHẢO SÁT
    // URL: PUT /admin/coaching-surveys/{id}/full
    // =================================================================================
    @PutMapping("/{id}/full")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_SURVEY_MANAGE + "')")
    public ApiResponse<Boolean> updateSurveyWithQuestions(@PathVariable("id") Long id, @RequestBody CreateSurveyRequest request) {

        Boolean result = adminSurveyManagementService.updateFullSurvey(id, request);

        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Cập nhật bài khảo sát thành công")
                .result(result)
                .build();
    }

    @GetMapping("/{id}/analytics")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_SURVEY_VIEW + "')")
    public ApiResponse<SurveyAnalyticsResponse> getSurveyAnalytics(@PathVariable("id") Long id) {
        SurveyAnalyticsResponse result = adminSurveyManagementService.getSurveyAnalytics(id);
        return ApiResponse.<SurveyAnalyticsResponse>builder()
                .code(1000)
                .message("Lấy dữ liệu thống kê thành công")
                .result(result)
                .build();
    }
}
