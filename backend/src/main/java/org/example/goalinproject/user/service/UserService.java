package org.example.goalinproject.user.service;

import org.example.goalinproject.user_management.dto.request.AssignRoleRequest;
import org.example.goalinproject.user_management.dto.request.CreateOfficeAdminRequest;
import org.example.goalinproject.user_management.dto.request.UpdateUserStatusRequest;
import org.example.goalinproject.user_management.dto.response.*;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.user.dto.response.UserResponse;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import java.util.List;

public interface UserService {
    /**
     * Lấy thông tin chi tiết của người dùng hiện tại đang đăng nhập
     *
     * @return UserResponse chứa thông tin cá nhân và profile tương ứng (Student/Instructor)
     */
    UserResponse getMyInfo(User user);
    List<User> findAllById(List<Long> userIds);

    User findById(Long id);

    User findByEmail(String email);

    Boolean existsById(Long id);
<<<<<<< HEAD

    List<Long> findUserIdsByEmailContaining(String keyword);
=======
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

//    @Transactional
//    RevokeAdminRoleResponse revokeOfficeAdmin(Long userId);

    @Transactional(readOnly = true)
    List<RoleResponse> getAllRoles(Boolean includePermissions, String status);

    List<String> getMyPermissions();

    List<UserDetailResponse> getAllUsers();
>>>>>>> origin/feature/enrollment
}
