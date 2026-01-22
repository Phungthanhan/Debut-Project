package org.example.goalinproject.user.service;

import org.example.goalinproject.admin.dto.request.AssignRoleRequest;
import org.example.goalinproject.admin.dto.request.CreateOfficeAdminRequest;
import org.example.goalinproject.admin.dto.request.UpdateUserStatusRequest;
import org.example.goalinproject.admin.dto.response.*;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.user.dto.response.UserResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

public interface UserService {
    /**
     * Lấy thông tin chi tiết của người dùng hiện tại đang đăng nhập
     *
     * @return UserResponse chứa thông tin cá nhân và profile tương ứng (Student/Instructor)
     */
    UserResponse getMyInfo(User user);

    @Transactional(readOnly = true)
    UserResponse getMyInfo();

    @Transactional(readOnly = true)
    UserDetailResponse getUserDetail(Long id);

    @Transactional
    CreateOfficeAdminResponse createOfficeAdmin(CreateOfficeAdminRequest request);

    @Transactional
    UpdateUserStatusResponse updateUserStatus(Long userId, UpdateUserStatusRequest request);

    @Transactional
    AssignRoleResponse assignUserRole(Long targetUserId, AssignRoleRequest request);

    @Transactional
    RevokeAdminRoleResponse revokeOfficeAdmin(Long userId);

    @Transactional(readOnly = true)
    List<RoleResponse> getAllRoles(Boolean includePermissions, String status);

    List<String> getMyPermissions();

    List<UserDetailResponse> getAllUsers();

}
