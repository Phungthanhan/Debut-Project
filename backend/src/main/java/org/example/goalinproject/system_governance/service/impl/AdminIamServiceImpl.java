package org.example.goalinproject.system_governance.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.response.ResponseObject;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.UserRepository;
import org.example.goalinproject.system_governance.dto.request.*;
import org.example.goalinproject.system_governance.dto.response.*;
import org.example.goalinproject.system_governance.repository.*;
import org.example.goalinproject.system_governance.service.AdminIamService;
import org.example.goalinproject.system_governance.service.AuditLogService;
import org.example.goalinproject.utils.Helper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminIamServiceImpl implements AdminIamService {

    private final SARoleRepository roleRepository;
    private final SAPermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final SAUserRepository saUserRepository;
    private final SAUserInvitationRepository invitationRepository;
    private final AuditLogService auditLogService;

    @Override
    public ResponseObject<?> getAllRoles() {
        List<Role> roles = roleRepository.findAll();
        List<RoleResponse> response = roles.stream()
                .filter(role -> !("SUPER_ADMIN").equals(role.getName()))
                .filter(role -> !("STUDENT").equals(role.getName()))
                .filter(role -> !("INSTRUCTOR").equals(role.getName()))
                .map(role -> RoleResponse.builder()
                        .id(role.getId())
                        .name(role.getName())
                        .description(role.getDescription())
                        .isSystemRole(role.getIsSystemRole())
                        .build())
                .collect(Collectors.toList());
        return new ResponseObject<>(response, HttpStatus.OK, "Success");
    }

    @Override
    public ResponseObject<?> getPermissionsByRole(Long roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        List<Permission> allPermissions = permissionRepository.findAll();
        Set<Long> assignedIds = role.getPermissions().stream().map(Permission::getId).collect(Collectors.toSet());

        // Group permission theo tên nhóm (giả sử permission có field groupName)
        Map<String, List<PermissionGroupResponse.PermissionDetail>> grouped = new HashMap<>();
        for (Permission p : allPermissions) {
            String group = p.getGroupName() != null ? p.getGroupName().split(":")[0] : "Other";
            grouped.computeIfAbsent(group, k -> new ArrayList<>()).add(
                    PermissionGroupResponse.PermissionDetail.builder()
                            .id(p.getId())
                            .code(p.getCode())
                            .name(p.getName())
                            .isAssigned(assignedIds.contains(p.getId()))
                            .build()
            );
        }

        List<PermissionGroupResponse> result = new ArrayList<>();
        grouped.forEach((k, v) -> result.add(PermissionGroupResponse.builder().group(k).permissions(v).build()));
        return new ResponseObject<>(result, HttpStatus.OK, "Success");
    }

    @Override
    @Transactional
    @CacheEvict(value = "user_permissions", allEntries = true)
    public ResponseObject<?> updateRolePermissions(Long roleId, UpdateRolePermissionRequest request) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        if (Boolean.TRUE.equals(role.getIsSystemRole()) && "SUPER_ADMIN".equals(role.getName())) {
            // Tùy nghiệp vụ, thường không cho sửa quyền SuperAdmin
        }

        List<Permission> newPerms = permissionRepository.findAllById(request.getPermissionIds());
        role.setPermissions(new HashSet<>(newPerms));
        roleRepository.save(role);

        auditLogService.logAction("UPDATE_ROLE_PERM", "Role", roleId, null, request.getPermissionIds().toString());
        return new ResponseObject<>(null, HttpStatus.OK, "Updated permissions");
    }

    @Override
    public ResponseObject<?> getUserEffectivePermissions(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        Set<String> permissions = user.getRoles().stream()
                .flatMap(r -> r.getPermissions().stream())
                .map(Permission::getCode)
                .collect(Collectors.toSet());
        return new ResponseObject<>(permissions, HttpStatus.OK, "Success");
    }

    @Override
    public ResponseObject<?> getAdmins(String search, int page, int limit) {
        Pageable pageable = Helper.createPageable(page, limit, "id", "desc");
        Page<User> admins = saUserRepository.findAdmins(search, pageable);

        List<AdminUserResponse> dtos = admins.getContent().stream().map(u -> AdminUserResponse.builder()
                .id(u.getId())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .status(u.getStatus() != null ? u.getStatus().name() : "INACTIVE")
                .lastLogin(u.getLastLoginAt())
                .roles(u.getRoles().stream().map(Role::getName).collect(Collectors.toList()))
                .build()).collect(Collectors.toList());
        return new ResponseObject<>(new PageImpl<>(dtos, pageable, admins.getTotalElements()), HttpStatus.OK, "Success");
    }

    @Override
    @Transactional
    public ResponseObject<?> inviteAdmin(InviteAdminRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã tồn tại");
        }
        UserInvitation invite = new UserInvitation();
        invite.setEmail(request.getEmail());
        invite.setInviteToken(UUID.randomUUID().toString());
        invite.setExpiresAt(LocalDateTime.now().plusDays(2));
        invite.setStatus("PENDING");
        // Lưu roleIds vào cột JSON hoặc bảng phụ tùy thiết kế DB của bạn
        invitationRepository.save(invite);

        // TODO: Gửi email invite

        return new ResponseObject<>("Invite sent", HttpStatus.CREATED, "Success");
    }

    @Override
    @Transactional
    public ResponseObject<?> revokeAdmin(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        // Logic xóa role admin
        user.getRoles().removeIf(r -> !"STUDENT".equals(r.getName()) && !"INSTRUCTOR".equals(r.getName()));
        userRepository.save(user);

        auditLogService.logAction("REVOKE_ADMIN", "User", userId, user.getEmail(), "Revoked");
        return new ResponseObject<>(null, HttpStatus.OK, "Revoked");
    }
    @Transactional
    public void initiateAdminTransfer(Long newAdminId, User currentSuperAdmin) {
        // 1. Kiểm tra quyền của người thực hiện
        if (!currentSuperAdmin.getRoles().stream().anyMatch(r -> r.getName().equals("SUPER_ADMIN"))) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        User newAdmin = userRepository.findById(newAdminId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        Role saRole = roleRepository.findByName("SUPER_ADMIN").orElseThrow();

        // 2. Thực hiện chuyển giao
        currentSuperAdmin.getRoles().remove(saRole);
        newAdmin.getRoles().add(saRole);

        userRepository.save(currentSuperAdmin);
        userRepository.save(newAdmin);

        // 3. Log Audit
        auditLogService.logAction("NORMAL_TRANSFER_SA", "User", newAdminId, currentSuperAdmin.getEmail(), "Transferred to " + newAdmin.getEmail());
    }
}
