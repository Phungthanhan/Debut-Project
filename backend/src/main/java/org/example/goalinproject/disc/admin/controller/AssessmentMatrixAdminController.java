package org.example.goalinproject.disc.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.HollandPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.admin.dto.request.CreateAssessmentMatrixRequest;
import org.example.goalinproject.disc.admin.dto.request.UpdateAssessmentMatrixRequest;
import org.example.goalinproject.disc.admin.dto.response.AssessmentMatrixResponse;
import org.example.goalinproject.disc.admin.service.AssessmentMatrixAdminService;
import org.example.goalinproject.entity.AssessmentMatrixMapping;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/assessment-matrix")
@RequiredArgsConstructor
public class AssessmentMatrixAdminController {

    private final AssessmentMatrixAdminService matrixService;

    @PostMapping
    // Bạn có thể tự định nghĩa quyền này trong bảng Permissions của DB
    @PreAuthorize("hasAuthority('" + HollandPermissions.HOLLAND_MATRIX_MANAGE + "')")
    public ApiResponse<AssessmentMatrixResponse> createMatrix(
            @CurrentUser User user,
            @RequestBody @Valid CreateAssessmentMatrixRequest request) {

        AssessmentMatrixResponse result = matrixService.createMatrix(user.getId(), request);

        return ApiResponse.<AssessmentMatrixResponse>builder()
                .code(1000)
                .message("Tạo cấu hình ma trận DISC x Holland thành công")
                .result(result)
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + HollandPermissions.HOLLAND_MATRIX_MANAGE + "')")
    public ApiResponse<AssessmentMatrixResponse> updateMatrix(
            @CurrentUser User user,
            @PathVariable Long id,
            @RequestBody UpdateAssessmentMatrixRequest request) {
        return ApiResponse.<AssessmentMatrixResponse>builder()
                .code(1000)
                .message("Cập nhật thành công")
                .result(matrixService.updateMatrix(user.getId(), id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + HollandPermissions.HOLLAND_MATRIX_MANAGE + "')")
    public ApiResponse<Void> deleteMatrix(@CurrentUser User user, @PathVariable Long id) {
        matrixService.deleteMatrix(user.getId(), id);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Xóa cấu hình thành công")
                .build();
    }

    @GetMapping
    @PreAuthorize("hasAuthority('" + HollandPermissions.HOLLAND_MATRIX_VIEW + "')")
    public ApiResponse<List<AssessmentMatrixMapping>> getAllMatrices() {
        return ApiResponse.<List<AssessmentMatrixMapping>>builder()
                .code(1000)
                .message("Lấy danh sách thành công")
                .result(matrixService.getAllMatrices())
                .build();
    }
}
