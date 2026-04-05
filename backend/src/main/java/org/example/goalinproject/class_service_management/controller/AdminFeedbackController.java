package org.example.goalinproject.class_service_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.FeedbackFormRequest;
import org.example.goalinproject.class_service_management.dto.request.FeedbackQuestionRequest;
import org.example.goalinproject.class_service_management.dto.response.FeedbackDashboardResponse;
import org.example.goalinproject.class_service_management.dto.response.PageResponse;
import org.example.goalinproject.class_service_management.service.FeedbackService;
import org.example.goalinproject.common.constant.FeedbackPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.FeedbackForm;
import org.example.goalinproject.entity.FeedbackFormQuestion;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminFeedbackController {
    private final FeedbackService feedbackService;

    // --- FORM FEEDBACK ---

    @GetMapping("/feedback-forms")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_FORM_VIEW + "')")
    public ApiResponse<PageResponse<FeedbackForm>> getAllForms(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) String appliesTo
    ) {
        return ApiResponse.<PageResponse<FeedbackForm>>builder()
                .result(feedbackService.getAllForms(page, size, search, isActive, appliesTo))
                .build();
    }

    @PostMapping("/feedback-forms")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_FORM_CREATE + "')")
    public ApiResponse<FeedbackForm> createForm(@RequestBody FeedbackFormRequest request) {
        return ApiResponse.<FeedbackForm>builder()
                .result(feedbackService.createForm(request))
                .build();
    }

    @GetMapping("/feedback-forms/{id}")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_FORM_VIEW + "')")
    public ApiResponse<FeedbackForm> getFormDetail(@PathVariable Long id) {
        return ApiResponse.<FeedbackForm>builder()
                .result(feedbackService.getFormDetail(id))
                .build();
    }

    @PutMapping("/feedback-forms/{id}")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_FORM_UPDATE + "')")
    public ApiResponse<FeedbackForm> updateForm(@PathVariable Long id, @RequestBody FeedbackFormRequest request) {
        return ApiResponse.<FeedbackForm>builder()
                .result(feedbackService.updateForm(id, request))
                .build();
    }

    @PatchMapping("/feedback-forms/{id}/publish")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_FORM_PUBLISH + "')")
    public ApiResponse<Void> publishForm(@PathVariable Long id) {
        feedbackService.publishForm(id);
        return ApiResponse.<Void>builder().message("Đã publish form").build();
    }

    @PatchMapping("/feedback-forms/{id}/archive")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_FORM_PUBLISH + "')")
    public ApiResponse<Void> archiveForm(@PathVariable Long id) {
        feedbackService.archiveForm(id);
        return ApiResponse.<Void>builder().message("Đã lưu trữ form").build();
    }

    // --- CÂU HỎI (QUESTIONS) ---

    @GetMapping("/feedback-forms/{id}/questions")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_FORM_VIEW + "')")
    public ApiResponse<List<FeedbackFormQuestion>> getQuestionsByForm(@PathVariable Long id, @RequestParam(required = false) Integer version) {
        return ApiResponse.<List<FeedbackFormQuestion>>builder()
                .result(feedbackService.getQuestionsByForm(id, version))
                .build();
    }

    @PostMapping("/feedback-forms/{id}/questions")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_FORM_UPDATE + "')")
    public ApiResponse<FeedbackFormQuestion> addQuestion(@PathVariable Long id, @RequestBody FeedbackQuestionRequest request) {
        return ApiResponse.<FeedbackFormQuestion>builder()
                .result(feedbackService.addQuestion(id, request))
                .build();
    }

    @PutMapping("/feedback-questions/{id}")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_FORM_UPDATE + "')")
    public ApiResponse<FeedbackFormQuestion> updateQuestion(@PathVariable Long id, @RequestBody FeedbackQuestionRequest request) {
        return ApiResponse.<FeedbackFormQuestion>builder()
                .result(feedbackService.updateQuestion(id, request))
                .build();
    }

    @DeleteMapping("/feedback-questions/{id}")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_FORM_DELETE + "')")
    public ApiResponse<Void> deleteQuestion(@PathVariable Long id) {
        feedbackService.deleteQuestion(id);
        return ApiResponse.<Void>builder().message("Đã xóa câu hỏi").build();
    }

    // --- API NHÂN BẢN FORM ---
    @PostMapping("/feedback-forms/{id}/clone")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_FORM_CREATE + "')")
    public ApiResponse<FeedbackForm> cloneForm(@PathVariable Long id) {
        return ApiResponse.<FeedbackForm>builder()
                .result(feedbackService.cloneForm(id))
                .message("Đã tạo bản sao Form thành công")
                .build();
    }

    @GetMapping("/feedback-dashboard")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_RESULT_VIEW + "')")
    public ApiResponse<FeedbackDashboardResponse> getDashboardStats() {
        return ApiResponse.<FeedbackDashboardResponse>builder()
                .result(feedbackService.getDashboardStats())
                .build();
    }
}
