package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.controller.AdminClassController;
import org.example.goalinproject.coaching_group.dto.request.ApproveDraftRequest; // Cần tạo thêm DTO này
import org.example.goalinproject.coaching_group.dto.request.OpenClassRequest;
import org.example.goalinproject.coaching_group.dto.response.*;
import org.example.goalinproject.coaching_group.service.AdminClassManagementService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.CoachingGroupPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.CoachingGroupActivityLog;
import org.example.goalinproject.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/coaching-group/classes")
@RequiredArgsConstructor
public class AdminCoachingGroupController {

    private final AdminClassManagementService adminClassManagementService;

    @GetMapping
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_CLASS_VIEW + "')")
    public ApiResponse<List<CoachingClassAdminResponse>> getClasses(
            @RequestParam(required = false) String status) {

        List<CoachingClassAdminResponse> classes = adminClassManagementService.getClassesByStatus(status);

        return ApiResponse.<List<CoachingClassAdminResponse>>builder()
                .code(1000)
                .message("Lấy danh sách lớp thành công")
                .result(classes)
                .build();
    }

    // API 4.4: CMS Mở lớp thực tế từ Blueprint (Tự tạo thủ công)
    // SỬA LẠI ĐƯỜNG DẪN NÀY THÊM CHỮ "/manual"
    @PostMapping("/manual")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_CLASS_CREATE + "')")
    public ApiResponse<OpenClassResponse> openClass(
            @RequestBody OpenClassRequest request, @CurrentUser User user) {

        OpenClassResponse response = adminClassManagementService.openClass(request, user.getId());

        return ApiResponse.<OpenClassResponse>builder()
                .code(1000)
                .message("Mở lớp thành công")
                .result(response)
                .build();
    }

    // ============================================================
    // FIX: BỔ SUNG API DUYỆT LỚP DO AI ĐỀ XUẤT (DRAFT -> OPEN)
    // ============================================================
    @PutMapping("/{class_id}/approve-draft")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_CLASS_APPROVE + "')")
    public ApiResponse<OpenClassResponse> approveDraftClass(
            @PathVariable("class_id") Long classId,
            @RequestBody ApproveDraftRequest request) { // Bác nhớ tạo class ApproveDraftRequest chứa coachId và timeSlot nhé

        OpenClassResponse response = adminClassManagementService.approveDraftClass(
                classId, request.getCoachId(), request.getTimeSlot()
        );

        return ApiResponse.<OpenClassResponse>builder()
                .code(1000)
                .message("Duyệt lớp Đề xuất thành công! Học sinh đã được chuyển trạng thái.")
                .result(response)
                .build();
    }

    @GetMapping("/{class_id}/students")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_CLASS_VIEW + "')")
    public ApiResponse<List<StudentInClassResponse>> getStudentsInClass(@PathVariable("class_id") Long classId) {
        // Truy vấn class_bookings theo matched_class_id = classId và status = PROPOSED_MATCH (hoặc MATCHED/CONFIRMED)
        // JOIN sang bảng student_profiles để lấy Tên và TargetType / DiscType trả về cho FE.
        List<StudentInClassResponse> students = adminClassManagementService.getStudentsByClassId(classId);

        return ApiResponse.<List<StudentInClassResponse>>builder()
                .code(1000)
                .message("Success")
                .result(students)
                .build();
    }

    // ============================================================
    // BỔ SUNG: API SỬA THÔNG TIN LỚP (ĐỔI GIẢNG VIÊN, ĐỔI GIỜ)
    // ============================================================
    @PutMapping("/{class_id}")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_CLASS_UPDATE + "')")
    public ApiResponse<Boolean> updateClass(
            @PathVariable("class_id") Long classId,
            @RequestBody OpenClassRequest request,
            @CurrentUser User user) { // Dùng tạm OpenClassRequest cũng được vì nó chứa đủ coachId, timeSlot

        Boolean result = adminClassManagementService.updateClassInfo(classId, request, user.getId());

        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Cập nhật thông tin Lớp học thành công")
                .result(result)
                .build();
    }

    // ============================================================
    // BỔ SUNG: API HỦY LỚP (CHUYỂN SANG CANCELLED VÀ NHẢ HỌC SINH)
    // ============================================================
    @DeleteMapping("/{class_id}")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_CLASS_CANCEL + "')")
    public ApiResponse<Boolean> cancelClass(@PathVariable("class_id") Long classId) {

        Boolean result = adminClassManagementService.cancelClassAndReleaseStudents(classId);

        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Hủy lớp thành công. Học sinh đã được đưa về Bể chờ.")
                .result(result)
                .build();
    }

    @DeleteMapping("/{class_id}/students/{student_id}")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_CLASS_KICK_STUDENT + "')")
    public ApiResponse<Boolean> removeStudentFromClass(
            @PathVariable("class_id") Long classId,
            @PathVariable("student_id") Long studentId,
            @CurrentUser User user) { // studentId ở đây là user_id

        Boolean result = adminClassManagementService.removeStudentAndReturnToPool(classId, studentId, user.getId());
        return ApiResponse.<Boolean>builder().code(1000).message("Đã trả học sinh về Bể chờ thành công").result(result).build();
    }

    // Lấy danh sách học sinh đang trong BỂ CHỜ phù hợp với lớp này
    @GetMapping("/{class_id}/available-students")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_CLASS_VIEW + "')")
    public ApiResponse<List<StudentInClassResponse>> getAvailableStudents(@PathVariable("class_id") Long classId) {
        List<StudentInClassResponse> students = adminClassManagementService.getAvailableStudentsForClass(classId);
        return ApiResponse.<List<StudentInClassResponse>>builder().code(1000).message("Thành công").result(students).build();
    }

    // Gắp học sinh từ BỂ CHỜ nhét vào lớp
    @PostMapping("/{class_id}/students/{student_id}")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_CLASS_UPDATE + "')")
    public ApiResponse<Boolean> addStudentToClass(
            @PathVariable("class_id") Long classId,
            @PathVariable("student_id") Long studentId) {
        Boolean result = adminClassManagementService.addStudentToClass(classId, studentId);
        return ApiResponse.<Boolean>builder().code(1000).message("Đã thêm học sinh vào lớp").result(result).build();
    }

    // ============================================================
    // API: LẤY LỊCH SỬ THAO TÁC (AUDIT LOG) CỦA LỚP COACHING
    // ============================================================
    @GetMapping("/{class_id}/logs")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_CLASS_VIEW + "')")
    public ApiResponse<List<CoachingGroupActivityLog>> getClassLogs(@PathVariable("class_id") Long classId) {

        List<CoachingGroupActivityLog> logs = adminClassManagementService.getClassActivityLogs(classId);

        return ApiResponse.<List<CoachingGroupActivityLog>>builder()
                .code(1000)
                .message("Lấy lịch sử thao tác thành công")
                .result(logs)
                .build();
    }

    // ============================================================
    // API: TÌM KIẾM NHÂN VIÊN VẬN HÀNH (OPERATOR) CHO COACHING
    // ============================================================
    @GetMapping("/operators/search")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_STAFF_VIEW + "')")
    public ApiResponse<List<OperatorResponse>> searchCoachingOperators(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        List<OperatorResponse> result = adminClassManagementService.searchCoachingOperators(keyword, page, limit);

        return ApiResponse.<List<OperatorResponse>>builder()
                .code(1000)
                .message("Tìm kiếm Operator thành công")
                .result(result)
                .build();
    }

    // ============================================================
    // API: LẤY THỐNG KÊ DASHBOARD
    // ============================================================
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_STATISTICS_VIEW + "')")
    public ApiResponse<ClassStatisticsResponse> getStatistics() {

        ClassStatisticsResponse stats = adminClassManagementService.getClassStatistics();

        return ApiResponse.<ClassStatisticsResponse>builder()
                .code(1000)
                .message("Lấy thống kê thành công")
                .result(stats)
                .build();
    }


}