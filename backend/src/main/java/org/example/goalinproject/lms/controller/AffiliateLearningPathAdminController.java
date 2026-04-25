package org.example.goalinproject.lms.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.affiliate.dto.response.AffiliateProfileResponse;
import org.example.goalinproject.common.constant.LmsPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.lms.dto.request.AddCourseToPathRequest;
import org.example.goalinproject.lms.dto.request.CreatePathRequest;
import org.example.goalinproject.lms.dto.response.AdminLmsDashboardResponse;
import org.example.goalinproject.lms.dto.response.EmployeeTrainingProfileResponse;
import org.example.goalinproject.lms.dto.response.LearningPathResponse;
import org.example.goalinproject.lms.service.AffiliateAssignmentService;
import org.example.goalinproject.lms.service.AffiliateLmsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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


    // API: Lấy danh sách Nhân sự In-house để điều phối
    // 🔥 Đã đổi đường dẫn từ "/affiliates" thành "/employees"
    @GetMapping("/employees")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_VIEW + "')")
    public ApiResponse<java.util.List<AffiliateProfileResponse>> getAffiliates() {
        return ApiResponse.<List<AffiliateProfileResponse>>builder()
                .code(1000)
                .message("Thành công")
                .result(lmsService.getAllAffiliatesWithPaths1())
                .build();
    }

    // API: Gán / Gỡ lộ trình cho CTV
    @PutMapping("/assign")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> assignPath(@RequestBody org.example.goalinproject.lms.dto.request.AssignPathRequest request) {
        lmsService.assignPathToAffiliate1(request);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật lộ trình thành công")
                .build();
    }

    // 3. Gán lộ trình HÀNG LOẠT
    @PutMapping("/assign/bulk")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> bulkAssignPath(@RequestBody org.example.goalinproject.lms.dto.request.BulkAssignPathRequest request) {
        lmsService.bulkAssignPathToAffiliates1(request);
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

    // =======================================================
    // 🛠️ API TEST: GIẢ LẬP LUỒNG ĐĂNG KÝ AFFILIATE MỚI
    // =======================================================
    @GetMapping("/test-register-affiliate/{userId}")
    public ApiResponse<String> simulateAffiliateRegistration(@PathVariable Long userId) {
        try {
            // Gọi thẳng vào Service vừa viết ở Bước 2
            lmsService.handleNewAffiliateRegistration(userId);

            return ApiResponse.<String>builder()
                    .code(1000)
                    .message("Giả lập thành công! Hãy vào DB (bảng affiliate_profiles) check xem user " + userId + " đã được gán learning_path_id chưa nhé.")
                    .build();
        } catch (Exception e) {
            return ApiResponse.<String>builder()
                    .code(9999)
                    .message("Lỗi: " + e.getMessage())
                    .build();
        }
    }


    // API: Gia hạn hoặc sửa Deadline cho Nhân sự
    @PutMapping("/employees/{userId}/extend-deadline")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> extendDeadline(
            @PathVariable Long userId,
            @RequestBody org.example.goalinproject.lms.dto.request.ExtendDeadlineRequest request) {

        lmsService.extendAffiliateDeadline1(userId, request);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã cập nhật Hạn chót thành công!")
                .build();
    }

    @GetMapping("/dashboard/stats")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_VIEW + "')")
    public ApiResponse<AdminLmsDashboardResponse> getDashboardStats() {
        return ApiResponse.<AdminLmsDashboardResponse>builder()
                .code(1000)
                .message("Lấy thống kê Dashboard thành công")
                .result(lmsService.getAdminDashboardStats()) // Gọi hàm Service bạn đã tạo ở bước trước
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<LearningPathResponse> updatePath(
            @PathVariable Long id,
            @Valid @RequestBody CreatePathRequest request) {
        return ApiResponse.<LearningPathResponse>builder()
                .code(1000)
                .message("Cập nhật lộ trình thành công")
                .result(lmsService.updateLearningPath(id, request))
                .build();
    }

    // API: Xóa Lộ trình
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> deletePath(@PathVariable Long id) {
        lmsService.deleteLearningPath(id);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã xóa lộ trình thành công")
                .build();
    }
    @PutMapping("/{pathId}/courses/reorder")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> reorderCoursesInPath(
            @PathVariable Long pathId,
            @RequestBody List<Long> courseIds) {

        lmsService.reorderCoursesInPath(pathId, courseIds);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật thứ tự khóa học thành công")
                .build();
    }
    // API: Gỡ 1 lộ trình cụ thể của 1 nhân sự
    @DeleteMapping("/employees/{userId}/paths/{pathId}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> unassignPath(@PathVariable Long userId, @PathVariable Long pathId) {
        lmsService.unassignPath(userId, pathId);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã gỡ lộ trình thành công")
                .build();
    }

    @PutMapping("/{id}/restore")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')") // Giữ nguyên quyền như lúc xóa
    public ApiResponse<Void> restoreLearningPath(@PathVariable("id") Long pathId) {
        lmsService.restoreLearningPath(pathId);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã khôi phục lộ trình thành công")
                .build();
    }

    // API: Lấy Hồ sơ Đào tạo 360 độ của Nhân sự (Lazy Loading cho Drawer FE)
    @GetMapping("/employees/{userId}/training-profile")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_VIEW + "')")
    public ApiResponse<EmployeeTrainingProfileResponse> getEmployeeTrainingProfile(@PathVariable Long userId) {
        return ApiResponse.<EmployeeTrainingProfileResponse>builder()
                .code(1000)
                .message("Lấy hồ sơ đào tạo thành công")
                .result(lmsService.getEmployeeTrainingProfile(userId))
                .build();
    }
}