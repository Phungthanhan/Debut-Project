package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.request.MoveStudentRequest;
import org.example.goalinproject.coaching_group.dto.response.PoolHeatmapResponse;
import org.example.goalinproject.coaching_group.dto.response.StudentInClassResponse;
import org.example.goalinproject.coaching_group.service.AdminPoolManagementService;
import org.example.goalinproject.common.constant.CoachingGroupPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/pool")
@RequiredArgsConstructor
public class AdminPoolController {

    private final AdminPoolManagementService adminPoolManagementService;

    // API 4.5: CMS Lấy Biểu đồ nhiệt (Heatmap) Bể chờ
    @GetMapping("/heatmap")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_POOL_MANAGE + "')")
    public ApiResponse<List<PoolHeatmapResponse>> getPoolHeatmap() {

        List<PoolHeatmapResponse> response = adminPoolManagementService.getPoolHeatmap();

        return ApiResponse.<List<PoolHeatmapResponse>>builder()
                .code(1000)
                .message("Success")
                .result(response)
                .build();
    }

    // API 4.6: CSKH Chuyển lớp thủ công
    @PutMapping("/move-student")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_POOL_MANAGE + "')")
    public ApiResponse<Boolean> moveStudent(
            @RequestBody MoveStudentRequest request) {

        Boolean result = adminPoolManagementService.moveStudent(request);

        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Chuyển lớp thành công. Học sinh đã nhận được yêu cầu thanh toán.")
                .result(result)
                .build();
    }
    // ============================================================
    // API: XEM CHI TIẾT 1 Ô HEATMAP
    // ============================================================
    @GetMapping("/heatmap/students")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_POOL_MANAGE + "')")
    public ApiResponse<List<StudentInClassResponse>> getStudentsInHeatmapCell(
            @RequestParam("tagKey") String tagKey,
            @RequestParam("timeSlot") String timeSlot) {

        List<StudentInClassResponse> students = adminPoolManagementService.getStudentsByHeatmapCell(tagKey, timeSlot);

        return ApiResponse.<List<StudentInClassResponse>>builder()
                .code(1000)
                .message("Lấy dữ liệu ô Heatmap thành công")
                .result(students)
                .build();
    }
}
