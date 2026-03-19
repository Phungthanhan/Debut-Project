package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.response.InstructorResponse;
import org.example.goalinproject.coaching_group.service.AdminInstructorService;
import org.example.goalinproject.common.constant.CoachingGroupPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/coaching-group")
@RequiredArgsConstructor
public class AdminInstructorController {

    private final AdminInstructorService adminInstructorService;

    // API Lấy danh sách giảng viên để gán vào lớp
    @GetMapping("/instructors")
    // Dùng chung quyền quản lý lớp/bể chờ
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_POOL_MANAGE + "')")
    public ApiResponse<List<InstructorResponse>> getAvailableInstructors() {

        List<InstructorResponse> response = adminInstructorService.getAvailableInstructors();

        return ApiResponse.<List<InstructorResponse>>builder()
                .code(1000)
                .message("Lấy danh sách giảng viên thành công")
                .result(response)
                .build();
    }
}
