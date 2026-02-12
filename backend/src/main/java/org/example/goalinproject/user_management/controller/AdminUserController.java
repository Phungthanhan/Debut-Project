package org.example.goalinproject.user_management.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.example.goalinproject.user_management.dto.request.AssignRoleRequest;
import org.example.goalinproject.user_management.dto.request.CreateOfficeAdminRequest;
import org.example.goalinproject.user_management.dto.request.UpdateUserStatusRequest;
import org.example.goalinproject.user_management.dto.response.*;
import org.example.goalinproject.user_management.service.AuditService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.user.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminUserController {
    private final UserService userService;
    private final AuditService auditService;


    @GetMapping("/users")
    public ApiResponse<List<UserDetailResponse>> getAllUsers() {
        return ApiResponse.<List<UserDetailResponse>>builder()
                .result(userService.getAllUsers())
                .build();
    }

    @GetMapping("/users/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_OFFICE_ADMIN')")
    public ApiResponse<UserDetailResponse> getUserDetail(@PathVariable Long id) {
        return ApiResponse.<UserDetailResponse>builder()
                .code(1000)
                .result(userService.getUserDetail(id))
                .build();
    }

    @PatchMapping("/users/{id}/status")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_OFFICE_ADMIN')")
    public ApiResponse<UpdateUserStatusResponse> updateUserStatus(
            @PathVariable Long id,
            @RequestBody @Valid UpdateUserStatusRequest request
    ) {
        return ApiResponse.<UpdateUserStatusResponse>builder()
                .code(1000)
                .message("Cập nhật trạng thái thành công")
                .result(userService.updateUserStatus(id, request))
                .build();
    }

    @PostMapping("/users/{id}/assign-role")
    public ResponseEntity<AssignRoleResponse> assignUserRole(@PathVariable Long id,
                                                             @RequestBody @Valid AssignRoleRequest request) {
        return ResponseEntity.ok(userService.assignUserRole(id, request));
    }


    @GetMapping("/users/{id}/audit-logs")
    public ResponseEntity<List<AuditLogResponse>> getUserAuditLogs(@PathVariable Long id) {
        return ResponseEntity.ok(auditService.getAuditLogsByUser(id));
    }

    // ================== 2. ROLE MANAGEMENT ==================

    @GetMapping("/roles")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_OFFICE_ADMIN')")
    public ApiResponse<List<RoleResponse>> getAllRoles(
            @RequestParam(required = false, defaultValue = "false") Boolean includePermissions,
            @RequestParam(required = false) String status
    ) {
        return ApiResponse.<List<RoleResponse>>builder()
                .code(1000)
                .result(userService.getAllRoles(includePermissions, status))
                .build();
    }

    // ================== 3. OFFICE ADMIN MANAGEMENT ==================

    @PostMapping("/admins")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN')")
    public ApiResponse<CreateOfficeAdminResponse> createOfficeAdmin(@RequestBody @Valid CreateOfficeAdminRequest request) {
        return ApiResponse.<CreateOfficeAdminResponse>builder()
                .code(1000)
                .message("Tạo Office Admin thành công")
                .result(userService.createOfficeAdmin(request))
                .build();
    }

//    @PatchMapping("/admins/{id}/revoke")
//    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN')")
//    public ApiResponse<RevokeAdminRoleResponse> revokeOfficeAdmin(@PathVariable Long id) {
//        return ApiResponse.<RevokeAdminRoleResponse>builder()
//                .code(1000)
//                .message("Thu hồi quyền Admin thành công")
//                .result(userService.revokeOfficeAdmin(id))
//                .build();
//    }
    @GetMapping("/audit-logs/all")
    @PreAuthorize("hasRole('SUPER_ADMIN')") // Chỉ Super Admin mới xem được tất cả
    public ResponseEntity<List<AuditLogResponse>> getAllSystemAuditLogs() {
        return ResponseEntity.ok(auditService.getAllAuditLogs());
    }

}