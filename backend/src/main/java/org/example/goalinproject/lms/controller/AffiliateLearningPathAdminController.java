package org.example.goalinproject.lms.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.LmsPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.lms.dto.request.AddCourseToPathRequest;
import org.example.goalinproject.lms.dto.request.CreatePathRequest;
import org.example.goalinproject.lms.dto.response.LearningPathResponse;
import org.example.goalinproject.lms.service.AffiliateLmsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/lms/paths")
@RequiredArgsConstructor
public class AffiliateLearningPathAdminController {

    private final AffiliateLmsService lmsService;

    // API: Tạo Lộ trình
    @PostMapping
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<LearningPathResponse> createPath(@Valid @RequestBody CreatePathRequest request) {
        return ApiResponse.<LearningPathResponse>builder()
                .code(1000)
                .message("Tạo lộ trình thành công")
                .result(lmsService.createLearningPath(request))
                .build();
    }

    // API: Gắn khóa học vào Lộ trình
    @PostMapping("/{id}/courses")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> addCourseToPath(
            @PathVariable("id") Long pathId,
            @Valid @RequestBody AddCourseToPathRequest request) {

        lmsService.addCourseToPath(pathId, request);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã thêm khóa học vào lộ trình")
                .build();
    }

    // API: Lấy danh sách tất cả Lộ trình (Admin)
    @GetMapping
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_VIEW + "')")
    public ApiResponse<java.util.List<LearningPathResponse>> getAllPaths() {
        return ApiResponse.<java.util.List<LearningPathResponse>>builder()
                .code(1000)
                .message("Thành công")
                .result(lmsService.getAllPaths())
                .build();
    }

    // API: Lấy danh sách Khóa học bên trong 1 Lộ trình (Admin)
    @GetMapping("/{id}/courses")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_VIEW + "')")
    public ApiResponse<java.util.List<org.example.goalinproject.lms.dto.response.CourseResponse>> getCoursesByPath(@PathVariable("id") Long pathId) {
        return ApiResponse.<java.util.List<org.example.goalinproject.lms.dto.response.CourseResponse>>builder()
                .code(1000)
                .message("Thành công")
                .result(lmsService.getCoursesByPath(pathId))
                .build();
    }


    // API: Lấy danh sách CTV để điều phối
    @GetMapping("/affiliates")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_VIEW + "')")
    public ApiResponse<java.util.List<org.example.goalinproject.lms.dto.response.AffiliateProfileResponse>> getAffiliates() {
        return ApiResponse.<java.util.List<org.example.goalinproject.lms.dto.response.AffiliateProfileResponse>>builder()
                .code(1000)
                .message("Thành công")
                .result(lmsService.getAllAffiliatesWithPaths())
                .build();
    }

    // API: Gán / Gỡ lộ trình cho CTV
    @PutMapping("/assign")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> assignPath(@RequestBody org.example.goalinproject.lms.dto.request.AssignPathRequest request) {
        lmsService.assignPathToAffiliate(request);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật lộ trình thành công")
                .build();
    }

    // 3. Gán lộ trình HÀNG LOẠT
    @PutMapping("/assign/bulk")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> bulkAssignPath(@RequestBody org.example.goalinproject.lms.dto.request.BulkAssignPathRequest request) {
        lmsService.bulkAssignPathToAffiliates(request);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật lộ trình hàng loạt thành công")
                .build();
    }

    // API: Xóa khóa học khỏi lộ trình
    @DeleteMapping("/{pathId}/courses/{courseId}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> removeCourseFromPath(@PathVariable Long pathId, @PathVariable Long courseId) {
        lmsService.removeCourseFromPath(pathId, courseId);
        return ApiResponse.<Void>builder().code(1000).message("Đã xóa khóa học khỏi lộ trình").build();
    }

    // API: Đổi vị trí khóa học (direction = "UP" hoặc "DOWN")
    @PutMapping("/{pathId}/courses/{courseId}/swap")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> swapCourseOrder(@PathVariable Long pathId, @PathVariable Long courseId, @RequestParam String direction) {
        lmsService.swapCourseOrderInPath(pathId, courseId, direction);
        return ApiResponse.<Void>builder().code(1000).message("Đổi vị trí thành công").build();
    }
}