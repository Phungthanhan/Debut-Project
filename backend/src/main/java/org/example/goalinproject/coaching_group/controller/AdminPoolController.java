package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.service.SmartBookingService;
import org.example.goalinproject.coaching_group.dto.request.CreateDraftClassFromPoolRequest;
import org.example.goalinproject.coaching_group.dto.request.MoveStudentRequest;
import org.example.goalinproject.coaching_group.dto.response.PoolHeatmapResponse;
import org.example.goalinproject.coaching_group.dto.response.ScheduleHeatmapResponse;
import org.example.goalinproject.coaching_group.dto.response.StudentInClassResponse;
import org.example.goalinproject.coaching_group.service.AdminPoolManagementService;
import org.example.goalinproject.common.constant.CoachingGroupPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/pool") // Base URL
@RequiredArgsConstructor
public class AdminPoolController {

    private final AdminPoolManagementService adminPoolManagementService;
    private final SmartBookingService smartBookingService;

    // ============================================================
    // 1. KICKOFF POOL (Dành cho Lớp Buổi 1 - Ưu tiên Lịch rảnh)
    // ============================================================

    @GetMapping("/kickoff-heatmap")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_POOL_VIEW + "')")
    public ApiResponse<List<ScheduleHeatmapResponse>> getKickoffPoolHeatmap(
            @RequestParam(required = false) Long pathwayId) { // 👉 Bổ sung param
        return ApiResponse.<List<ScheduleHeatmapResponse>>builder()
                .code(1000)
                .message("Lấy dữ liệu Kickoff Pool thành công")
                .result(adminPoolManagementService.getKickoffHeatmap(pathwayId))
                .build();
    }

    @GetMapping("/kickoff-heatmap/students")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_POOL_VIEW + "')")
    public ApiResponse<List<StudentInClassResponse>> getStudentsBySchedule(
            @RequestParam String dayOfWeek,
            @RequestParam String timeSlot,
            @RequestParam(required = false) Long pathwayId) { // 👉 Bổ sung param
        return ApiResponse.<List<StudentInClassResponse>>builder()
                .code(1000)
                .message("Lấy danh sách học viên rảnh theo lịch thành công")
                .result(adminPoolManagementService.getStudentsBySchedule(dayOfWeek, timeSlot, pathwayId))
                .build();
    }

    // ============================================================
    // 2. DEEP-DIVE POOL (Dành cho Lớp Chuyên sâu - Ưu tiên Tags)
    // ============================================================

    @GetMapping("/deepdive-heatmap")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_POOL_VIEW + "')")
    public ApiResponse<List<PoolHeatmapResponse>> getDeepDivePoolHeatmap() {
        return ApiResponse.<List<PoolHeatmapResponse>>builder()
                .code(1000)
                .message("Lấy dữ liệu Deep-dive Pool thành công")
                .result(adminPoolManagementService.getDeepDiveHeatmap())
                .build();
    }

    @GetMapping("/deepdive-heatmap/students")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_POOL_VIEW + "')")
    public ApiResponse<List<StudentInClassResponse>> getStudentsByHeatmapCell(
            @RequestParam String tagKey,
            @RequestParam String pathwayName,
            @RequestParam Integer sessionIndex) {
        return ApiResponse.<List<StudentInClassResponse>>builder()
                .code(1000)
                .message("Lấy danh sách học viên theo Tag thành công")
                .result(adminPoolManagementService.getStudentsByHeatmapCell(tagKey, pathwayName, sessionIndex))
                .build();
    }

    // ============================================================
    // 3. CÁC THAO TÁC (Tạo Lớp Nháp, Kéo Thả, Vớt Học Sinh)
    // ============================================================

    @PostMapping("/create-draft-class")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_POOL_MANAGE + "')")
    public ApiResponse<Boolean> createDraftClassFromPool(
            @RequestBody CreateDraftClassFromPoolRequest request) {

        Boolean result = adminPoolManagementService.createDraftClassFromPool(request);
        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Tạo lớp nháp thành công!")
                .result(result)
                .build();
    }

    @PostMapping("/move-student")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_POOL_MANAGE + "')")
    public ApiResponse<Boolean> moveStudent(
            @RequestBody MoveStudentRequest request) {

        Boolean result = adminPoolManagementService.moveStudent(request);
        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Chuyển lớp thành công. Học sinh đã được gán vào lớp.")
                .result(result)
                .build();
    }

    @GetMapping("/search")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_POOL_VIEW + "')")
    public ApiResponse<List<StudentInClassResponse>> searchStudents(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(required = false) String targetType) {

        return ApiResponse.<List<StudentInClassResponse>>builder()
                .code(1000)
                .message("Tìm kiếm học sinh đang chờ")
                .result(adminPoolManagementService.searchPoolStudents(keyword, targetType))
                .build();
    }

    @PostMapping("/return-to-pool")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_POOL_MANAGE + "')")
    public ApiResponse<Boolean> returnStudentToPool(
            @RequestParam Long studentId,
            @RequestParam Long classId) {

        Boolean result = adminPoolManagementService.returnStudentToPool(studentId, classId);
        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Đã trả học viên về Bể chờ thành công.")
                .result(result)
                .build();
    }

    // Thêm xuống dưới cùng của AdminPoolController

    @DeleteMapping("/draft-class/{classId}")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_POOL_MANAGE + "')")
    public ApiResponse<Boolean> deleteDraftClass(@PathVariable Long classId) {
        Boolean result = adminPoolManagementService.deleteDraftClass(classId);
        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Đã xóa Lớp Nháp và trả toàn bộ học viên về Bể chờ.")
                .result(result)
                .build();
    }

    @PostMapping("/empty-draft")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_POOL_MANAGE + "')")
    public ApiResponse<Boolean> createEmptyDraftClass(@RequestBody org.example.goalinproject.coaching_group.dto.request.CreateEmptyDraftRequest request) {
        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Tạo khung lớp trống thành công!")
                .result(adminPoolManagementService.createEmptyDraft(request))
                .build();
    }

    // ============================================================
    // BỔ SUNG: API TÌM MENTOR RẢNH BẰNG SMART BOOKING
    // ============================================================
    @GetMapping("/smart-booking/suggest-coach")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_POOL_MANAGE + "')")
    public ApiResponse<org.example.goalinproject.class_service_management.dto.response.InstructorProfileDTO> suggestBestCoach(
            @RequestParam @DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime startTime,
            @RequestParam Integer durationMinutes) {

        // Tính toán endTime
        java.time.LocalDateTime endTime = startTime.plusMinutes(durationMinutes);

        // CẦN INJECT THÊM SmartBookingService Ở ĐẦU FILE CONTROLLER NHÉ!
        // private final org.example.goalinproject.class_service_management.service.SmartBookingService smartBookingService;
        var bestCoach = smartBookingService.suggestBestInstructor(startTime, endTime);

        if (bestCoach == null) {
            return ApiResponse.<org.example.goalinproject.class_service_management.dto.response.InstructorProfileDTO>builder()
                    .code(1001)
                    .message("Không tìm thấy Giảng viên nào rảnh trong khung giờ này.")
                    .build();
        }

        return ApiResponse.<org.example.goalinproject.class_service_management.dto.response.InstructorProfileDTO>builder()
                .code(1000)
                .message("Đã tìm thấy Giảng viên phù hợp nhất!")
                .result(bestCoach)
                .build();
    }
}