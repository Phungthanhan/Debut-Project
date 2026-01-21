package org.example.goalinproject.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.example.goalinproject.admin.dto.request.AssignRoleRequest;
import org.example.goalinproject.admin.dto.request.CreateOfficeAdminRequest;
import org.example.goalinproject.admin.dto.request.UpdateUserStatusRequest;
import org.example.goalinproject.admin.dto.response.*;
import org.example.goalinproject.admin.service.AuditService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.user.dto.response.UserResponse;
import org.example.goalinproject.user.service.UserService;
// Removed unused import: UserServiceImpl
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin") // URL: /admin/users
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;
    private final AuditService auditService;

    // ================== 1. USER MANAGEMENT (/admin/users) ==================

    @GetMapping("/users/me")
    public ApiResponse<UserResponse> getMyInfo() {
        return ApiResponse.<UserResponse>builder()
                .code(1000)
                .result(userService.getMyInfo())
                .build();
    }

    @GetMapping("/users/{id}")
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'OFFICE_ADMIN')")
    public ApiResponse<UserDetailResponse> getUserDetail(@PathVariable Long id) {
        return ApiResponse.<UserDetailResponse>builder()
                .code(1000)
                .result(userService.getUserDetail(id))
                .build();
    }

    @PatchMapping("/users/{id}/status")
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'OFFICE_ADMIN')")
    public ApiResponse<UpdateUserStatusResponse> updateUserStatus(
            @PathVariable Long id,
            @RequestBody UpdateUserStatusRequest request
    ) {
        return ApiResponse.<UpdateUserStatusResponse>builder()
                .code(1000)
                .message("Cập nhật trạng thái thành công")
                .result(userService.updateUserStatus(id, request))
                .build();
    }

    @PutMapping("/users/{id}/roles")
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN')") // Chỉ Super Admin mới được gán quyền
    public ApiResponse<AssignRoleResponse> assignUserRole(
            @PathVariable Long id,
            @RequestBody @Valid AssignRoleRequest request
    ) {
        return ApiResponse.<AssignRoleResponse>builder()
                .code(1000)
                .message("Phân quyền thành công")
                .result(userService.assignUserRole(id, request))
                .build();
    }

    @GetMapping("/users/{id}/audit-logs")
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'OFFICE_ADMIN')")
    public ApiResponse<List<AuditLogResponse>> getUserRoleAuditLogs(
            @PathVariable Long id,
            @RequestParam(value = "entity", defaultValue = "user_role") String entity
    ) {
        return ApiResponse.<List<AuditLogResponse>>builder()
                .code(1000)
                .result(auditService.getUserRoleAuditLogs(id, entity))
                .build();
    }

    @GetMapping("/users/roles")
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'OFFICE_ADMIN')")
    public ApiResponse<List<RoleResponse>> getAllRoles(
            @RequestParam(required = false, defaultValue = "false") Boolean includePermissions,
            @RequestParam(required = false) String status
    ) {
        return ApiResponse.<List<RoleResponse>>builder()
                .code(1000)
                .result(userService.getAllRoles(includePermissions, status))
                .build();
    }

    // ================== 2. OFFICE ADMIN MANAGEMENT (/admin/admins) ==================

    @PostMapping("/admins")
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN')")
    public ApiResponse<CreateOfficeAdminResponse> createOfficeAdmin(@RequestBody @Valid CreateOfficeAdminRequest request) {
        return ApiResponse.<CreateOfficeAdminResponse>builder()
                .code(1000)
                .message("Tạo Office Admin thành công")
                .result(userService.createOfficeAdmin(request))
                .build();
    }

    @DeleteMapping("/admins/{id}/revoke")
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN')")
    public ApiResponse<RevokeAdminRoleResponse> revokeOfficeAdmin(@PathVariable Long id) {
        return ApiResponse.<RevokeAdminRoleResponse>builder()
                .code(1000)
                .message("Thu hồi quyền Admin thành công")
                .result(userService.revokeOfficeAdmin(id))
                .build();
    }
}