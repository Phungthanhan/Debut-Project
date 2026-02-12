package org.example.goalinproject.class_preparation.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_preparation.dto.request.AIAdvisorRequest;
import org.example.goalinproject.class_preparation.dto.request.CreateNoteRequest;
import org.example.goalinproject.class_preparation.dto.response.AIAdvisorResponse;
import org.example.goalinproject.class_preparation.dto.response.ClassInsightResponse;
import org.example.goalinproject.class_preparation.dto.response.OrientationProfileResponse;
import org.example.goalinproject.class_preparation.dto.response.StudentCardResponse;
import org.example.goalinproject.class_preparation.service.ClassPreparationService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.ClassPrepPermissions;
import org.example.goalinproject.common.constant.DiscPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ClassPreparationController {

    private final ClassPreparationService classPreparationService;

    // API 1: Dành cho Lớp học / Workshop
    @GetMapping("/classes/{classId}/preparation/insights")
    @PreAuthorize("hasAuthority('" + ClassPrepPermissions.CLASS_PREP_VIEW + "')")
    public ApiResponse<ClassInsightResponse> getClassInsights(@PathVariable Long classId, @CurrentUser User user) {
        return ApiResponse.<ClassInsightResponse>builder()
                .result(classPreparationService.getClassInsights(classId, user.getId()))
                .build();
    }

    // API 2: Dành cho Coaching (MỚI)
    @GetMapping("/coaching-sessions/{sessionId}/preparation/insights")
    @PreAuthorize("hasAuthority('" + ClassPrepPermissions.COACHING_PREP_VIEW + "')")
    public ApiResponse<ClassInsightResponse> getCoachingInsights(@PathVariable Long sessionId, @CurrentUser User user) {
        return ApiResponse.<ClassInsightResponse>builder()
                .result(classPreparationService.getCoachingInsights(sessionId, user.getId()))
                .build();
    }

    // API 2: Lấy danh sách học viên (Smart Roster)
    @GetMapping("/classes/{classId}/preparation/participants")
    @PreAuthorize("hasAuthority('" + ClassPrepPermissions.CLASS_PREP_VIEW + "')")
    public ApiResponse<List<StudentCardResponse>> getClassParticipants(@PathVariable Long classId, @CurrentUser User user) {
        return ApiResponse.<List<StudentCardResponse>>builder()
                .result(classPreparationService.getClassParticipants(classId, user.getId()))
                .build();
    }

    @GetMapping("/coaching-sessions/{sessionId}/preparation/participants")
    @PreAuthorize("hasAuthority('" + ClassPrepPermissions.COACHING_PREP_VIEW + "')")
    public ApiResponse<List<StudentCardResponse>> getCoachingParticipants(
            @PathVariable Long sessionId,
            @CurrentUser User user) {
        return ApiResponse.<List<StudentCardResponse>>builder()
                .result(classPreparationService.getCoachingParticipants(sessionId, user.getId()))
                .build();
    }

    // API AI Advisor (Tốn tài nguyên -> Cần quyền Action)
    @PostMapping("/classes/{classId}/preparation/ai-advisor")
    @PreAuthorize("hasAuthority('" + ClassPrepPermissions.CLASS_PREP_ACTION + "')")
    public ApiResponse<AIAdvisorResponse> getClassAdvice(
            @PathVariable Long classId,
            @RequestBody AIAdvisorRequest request,
            @CurrentUser User user) {

        return ApiResponse.<AIAdvisorResponse>builder()
                .result(classPreparationService.getAIAdvice(classId, null, request, user.getId()))
                .build();
    }

    @PostMapping("/coaching-sessions/{sessionId}/preparation/ai-advisor")
    @PreAuthorize("hasAuthority('" + ClassPrepPermissions.COACHING_PREP_ACTION + "')")
    public ApiResponse<AIAdvisorResponse> getCoachingAdvice(
            @PathVariable Long sessionId,
            @RequestBody AIAdvisorRequest request,
            @CurrentUser User user) {

        return ApiResponse.<AIAdvisorResponse>builder()
                .result(classPreparationService.getAIAdvice(null, sessionId, request, user.getId()))
                .build();
    }

    // API 4.1: Xem hồ sơ định hướng
    @GetMapping("/classes/{classId}/students/{studentId}/orientation-profile")
    @PreAuthorize("hasAuthority('" + ClassPrepPermissions.CLASS_PREP_VIEW + "')")
    public ApiResponse<OrientationProfileResponse> getStudentProfile(
            @PathVariable Long classId,
            @PathVariable Long studentId,
            @CurrentUser User currentUser) {

        return ApiResponse.<OrientationProfileResponse>builder()
                .result(classPreparationService.getOrientationProfile(classId, null, studentId, currentUser.getId()))
                .build();
    }

    @GetMapping("/coaching-sessions/{sessionId}/students/{studentId}/orientation-profile")
    @PreAuthorize("hasAuthority('" + ClassPrepPermissions.COACHING_PREP_VIEW + "')")
    public ApiResponse<OrientationProfileResponse> getCoachingStudentProfile(
            @PathVariable Long sessionId,
            @PathVariable Long studentId,
            @CurrentUser User currentUser) {

        return ApiResponse.<OrientationProfileResponse>builder()
                .result(classPreparationService.getOrientationProfile(null, sessionId, studentId, currentUser.getId()))
                .build();
    }

    // API cho Class/Workshop
    @PostMapping("/classes/{classId}/students/{studentId}/note")
    @PreAuthorize("hasAuthority('" + ClassPrepPermissions.CLASS_PREP_ACTION + "')")
    public ApiResponse<Void> createClassNote(
            @PathVariable Long classId,
            @PathVariable Long studentId,
            @RequestBody CreateNoteRequest request,
            @CurrentUser User currentUser) {

        classPreparationService.createStudentNote(classId, null, studentId, request, currentUser.getId());
        return ApiResponse.<Void>builder().message("Lưu ghi chú lớp học thành công").build();
    }

    // API cho Coaching (MỚI)
    @PostMapping("/coaching-sessions/{sessionId}/students/{studentId}/note")
    @PreAuthorize("hasAuthority('" + ClassPrepPermissions.COACHING_PREP_ACTION + "')")
    public ApiResponse<Void> createCoachingNote(
            @PathVariable Long sessionId,
            @PathVariable Long studentId,
            @RequestBody CreateNoteRequest request,
            @CurrentUser User currentUser) {

        classPreparationService.createStudentNote(null, sessionId, studentId, request, currentUser.getId());
        return ApiResponse.<Void>builder().message("Lưu ghi chú coaching thành công").build();
    }
}