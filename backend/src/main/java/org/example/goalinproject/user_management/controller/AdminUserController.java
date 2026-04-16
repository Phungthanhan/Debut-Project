package org.example.goalinproject.user_management.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.example.goalinproject.common.constant.UserManagementPermissions;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.UserRepository;
import org.example.goalinproject.user.dto.response.UserResponse;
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
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminUserController {
    private final UserService userService;
    private final AuditService auditService;
    private final UserRepository userRepository;

    @GetMapping("/users")
    @PreAuthorize("hasAuthority('"+ UserManagementPermissions.USER_VIEW +"')")
    public ApiResponse<List<UserDetailResponse>> getAllUsers() {
        return ApiResponse.<List<UserDetailResponse>>builder()
                .result(userService.getAllUsers())
                .build();
    }

    @GetMapping("/users/{id}")
    @PreAuthorize("hasAuthority('"+ UserManagementPermissions.USER_VIEW +"')")
    public ApiResponse<UserDetailResponse> getUserDetail(@PathVariable Long id) {
        return ApiResponse.<UserDetailResponse>builder()
                .code(1000)
                .result(userService.getUserDetail(id))
                .build();
    }

    @PatchMapping("/users/{id}/status")
    @PreAuthorize("hasAuthority('"+ UserManagementPermissions.USER_UPDATE +"')")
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
    @PreAuthorize("hasAuthority('"+ UserManagementPermissions.USER_UPDATE +"')")
    public ResponseEntity<AssignRoleResponse> assignUserRole(@PathVariable Long id,
                                                             @RequestBody @Valid AssignRoleRequest request) {
        return ResponseEntity.ok(userService.assignUserRole(id, request));
    }


    @GetMapping("/users/{id}/audit-logs")
    @PreAuthorize("hasAuthority('"+ UserManagementPermissions.AUDIT_VIEW +"')")
    public ResponseEntity<List<AuditLogResponse>> getUserAuditLogs(@PathVariable Long id) {
        return ResponseEntity.ok(auditService.getAuditLogsByUser(id));
    }

    // ================== 2. ROLE MANAGEMENT ==================

    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('"+ UserManagementPermissions.ROLE_VIEW +"')")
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
    @PreAuthorize("hasAuthority('"+ UserManagementPermissions.ADMIN_MANAGE+ "')")
    public ApiResponse<CreateOfficeAdminResponse> createOfficeAdmin(@RequestBody @Valid CreateOfficeAdminRequest request) {
        return ApiResponse.<CreateOfficeAdminResponse>builder()
                .code(1000)
                .message("Tạo Office Admin thành công")
                .result(userService.createOfficeAdmin(request))
                .build();
    }
    
    @GetMapping("/audit-logs/all")
    @PreAuthorize("hasAuthority('"+ UserManagementPermissions.AUDIT_VIEW +"')")
    public ResponseEntity<List<AuditLogResponse>> getAllSystemAuditLogs() {
        return ResponseEntity.ok(auditService.getAllAuditLogs());
    }

    @GetMapping("/users/by-role")
    @PreAuthorize("hasAuthority('"+ UserManagementPermissions.USER_VIEW +"')")
    public ApiResponse<List<UserResponse>> getUsersByRole(@RequestParam String role) {
        List<User> users = userRepository.findByRoles_NameNative(role.toUpperCase().trim());

        List<UserResponse> responseList = users.stream().map(user ->
                UserResponse.builder()
                        .id(user.getId())
                        .email(user.getEmail())
                        .fullName(user.getFullName())
                        .build()
        ).collect(Collectors.toList());

        return ApiResponse.<List<UserResponse>>builder()
                .result(responseList)
                .build();
    }

    @GetMapping("/users/operators")
    @PreAuthorize("hasAuthority('"+ UserManagementPermissions.USER_VIEW +"')")
    public ApiResponse<List<UserResponse>> getAvailableOperators() {
        List<User> operators = userRepository.findAvailableOperators();

        List<UserResponse> response = operators.stream().map(u ->
                UserResponse.builder()
                        .id(u.getId())
                        .email(u.getEmail())
                        .fullName(u.getFullName())
                        .build()
        ).collect(Collectors.toList());

        return ApiResponse.<List<UserResponse>>builder().result(response).build();
    }

}